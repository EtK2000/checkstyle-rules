package com.etk2000.checkstyle.inputs.pipeline;

// === case: rewrap_operator_additive ===
class T {
	long add() {
		return 3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}

	long subtract() {
		return 3000000000L
				- cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}
}
// === end ===

// === case: rewrap_operator_annotated_field_initializer ===
class T {
	@Deprecated
	long total = 3000000000L
			+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
}
// === end ===

// === case: rewrap_operator_annotation_nested_left ===
class T {
	@Max(@Range(from = 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, to = cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc))
	long value;
}
// === end ===

// === case: rewrap_operator_annotation_value ===
class T {
	@Maxima(
			3000000000L
					+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
	)
	long value;
}
// === end ===

// === case: rewrap_operator_anonymous_class_operand ===
class T {
	long m() {
		return first + new Holder() {}.hashCode() + 3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_operator_argument_label_left ===
class T {
	long m() {
		return use(/* n= */ 3000000000L) + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_operator_argument_line ===
class T {
	void m() {
		consumeEverything(
				3000000000L
						+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_operator_array_initializer_left ===
class T {
	long[] values =
			{3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb};
}
// === end ===

// === case: rewrap_operator_arrow_and_method_ref_kept ===
class T {
	boolean anyMatch() {
		return values.stream().anyMatch(x -> x > 3000000000L)
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}

	long count() {
		return values.stream().map(Long::valueOf).count() + 3000000000L
				+ cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}
}
// === end ===

// === case: rewrap_operator_assignment_targets ===
class T {
	void m() {
		firstTarget = accumulated = 3000000000L
				+ eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee;
		total = 3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		this.total = 3000000000L
				+ cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
		values[first + second] = 3000000000L
				+ dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd;
	}
}
// === end ===

// === case: rewrap_operator_bitwise ===
class T {
	long and() {
		return 3000000000L
				& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}

	long or() {
		return 3000000000L
				| cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}

	long xor() {
		return 3000000000L
				^ dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd;
	}
}
// === end ===

// === case: rewrap_operator_block_lambda_among_several_left ===
class T {
	void m() {
		register(
				first,
				() -> { return 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; }
		);
	}
}
// === end ===

// === case: rewrap_operator_block_lambda_body ===
class T {
	void m() {
		use(() -> {
			return 3000000000L
					+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		});
	}
}
// === end ===

// === case: rewrap_operator_braceless_body_braced ===
class T {
	long a(boolean flag) {
		if (flag) {
			return 3000000000L
					+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		}
		return first;
	}

	long b(boolean flag) {
		if (flag)
			return first;
		else {
			return 3000000000L
					+ cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
		}
	}

	void c(boolean flag) {
		while (flag) {
			accumulated += 3000000000L
					+ dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd;
		}
	}
}
// === end ===

// === case: rewrap_operator_calls_side_by_side ===
class T {
	void m() {
		if (check(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
				&& check(flag ? first : second))
			use(first);
	}
}
// === end ===

// === case: rewrap_operator_case_group_return ===
class T {
	long m(int value) {
		switch (value) {
			case 1: return 3000000000L
					+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
			case 2:
				use(value);
			default:
				use(0);
		}
		return value;
	}
}
// === end ===

// === case: rewrap_operator_casts ===
class T {
	long cast() {
		return (int) 3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}

	long castParenthesized() {
		return (long) (3000000000L + cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc);
	}

	long castReceiver() {
		return ((Holder) holder).count(3000000000L)
				+ dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd;
	}
}
// === end ===

// === case: rewrap_operator_char_literal_operands ===
class T {
	String plus() {
		return '+' + 3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}

	String quote() {
		return '"' + 3000000000L
				+ cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}

	String slash() {
		return '/' + 3000000000L
				+ dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd;
	}
}
// === end ===

// === case: rewrap_operator_comment_moved_then_break ===
class T {
	long m() {
		// why
		return 3000000000L + first
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_operator_comparisons_kept ===
class T {
	boolean bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb = x == 3000000000L
			|| y <= z;
}
// === end ===

// === case: rewrap_operator_declarator_continuation_line ===
class T {
	void m() {
		final long first = 1,
				second = 3000000000L
						+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		use(first, second);
	}
}
// === end ===

// === case: rewrap_operator_declarators ===
class T {
	void m() {
		final long first = 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb,
				second = dddddddddddddddddddddddddddddddddddddddddddddddddd + eeeeeeeeeeeeeeeeeeee;
		final var total = 3000000000L
				+ ffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff;
		use(first, second, total);
	}
}
// === end ===

// === case: rewrap_operator_directive_left ===
class T {
	long m() {
		return 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // NOSONAR
	}
}
// === end ===

// === case: rewrap_operator_do_while_condition ===
class T {
	void m() {
		do --count;
		while (3000000000L > first
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_operator_do_while_condition_after_brace ===
class T {
	void m() {
		do {
			use(first);
			use(second);
		} while (3000000000L > first
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_operator_else_if_condition ===
class T {
	void m() {
		if (flag)
			use(first);
		else if (3000000000L > first
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
			use(second);
	}
}
// === end ===

// === case: rewrap_operator_enum ===
enum E {
	FIRST(
			3000000000L
					+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb,
			first
	),
	SECOND(1, 2) {
		long total = 3000000000L
				+ cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	};

	E(long value, long other) {
		use(value, other);
	}
}
// === end ===

// === case: rewrap_operator_equality ===
class T {
	boolean equal() {
		return 3000000000L
				== bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}

	boolean notEqual() {
		return 3000000000L
				!= cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}
}
// === end ===

// === case: rewrap_operator_for_header_left ===
class T {
	void m() {
		for (long i = 1; i < 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; ++i)
			use(i);
	}
}
// === end ===

// === case: rewrap_operator_generics_not_operators ===
class T {
	boolean comparedWitness() {
		return holder.<Long>get(3000000000L)
				< cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}

	void nested() {
		if (holder.<List<Long>>get(3000000000L) != null
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
			use(first);
	}
}
// === end ===

// === case: rewrap_operator_greedy_at_limit ===
class T {
	long m() {
		return 3000000000L + aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				+ cc;
	}
}
// === end ===

// === case: rewrap_operator_greedy_condition_paren ===
class T {
	void atLimit() {
		if (3000000000L > aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb && cccccccccccccccccccccccccccccccccccccccccccccccccccccccc)
			use(first);
	}

	void oneOver() {
		if (3000000000L > dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd
				&& eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee
				&& fffffffffffffffffffffffffffffffffffffffffffffffffffffffff)
			use(first);
	}
}
// === end ===

// === case: rewrap_operator_greedy_one_over ===
class T {
	long m() {
		return 3000000000L + aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb + cc;
	}
}
// === end ===

// === case: rewrap_operator_greedy_semicolon_at_limit ===
class T {
	long m() {
		return 3000000000L + aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb + cccccccccccccccccccccccccccccccccccccccccccccccccc;
	}
}
// === end ===

// === case: rewrap_operator_greedy_semicolon_one_over ===
class T {
	long m() {
		return 3000000000L + aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				+ ccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}
}
// === end ===

// === case: rewrap_operator_if_condition ===
class T {
	void m() {
		if (3000000000L > first
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
			use(first);
	}
}
// === end ===

// === case: rewrap_operator_if_condition_braced ===
class T {
	void m() {
		if (3000000000L > first
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) {
			use(first);
			use(second);
		}
	}
}
// === end ===

// === case: rewrap_operator_inline_comment_moved_then_break ===
class T {
	long m() {
		/* why */
		return 3000000000L + first
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_operator_instanceof ===
class T {
	boolean pattern() {
		return holder(3000000000L) instanceof Long value
				&& value > cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}

	boolean type() {
		return holder(3000000000L)
				instanceof Holderxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx;
	}
}
// === end ===

// === case: rewrap_operator_intersection_cast_kept ===
class T {
	long m() {
		return ((Runnable & Serializable) task).hashCode() + 3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_operator_label_left ===
class T {
	void m() {
		outer: while (3000000000L > first && bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
			use(first);
	}
}
// === end ===

// === case: rewrap_operator_logical ===
class T {
	boolean and() {
		return 3000000000L > first
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}

	boolean or() {
		return 3000000000L > first
				|| cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}
}
// === end ===

// === case: rewrap_operator_mid_line_tab ===
class T {
	long m() {
		return 3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_operator_multiplicative ===
class T {
	long divide() {
		return 3000000000L
				/ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}

	long multiply() {
		return 3000000000L
				* cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}

	long remainder() {
		return 3000000000L
				% dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd;
	}
}
// === end ===

// === case: rewrap_operator_nested_class_indent ===
class T {
	class U {
		class V {
			long m() {
				return 3000000000L
						+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
			}
		}
	}
}
// === end ===

// === case: rewrap_operator_nested_lambda_body ===
class T {
	void m() {
		use(x ->
				y -> x + y + 3000000000L
						+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_operator_nested_ternary_operand ===
class T {
	long m() {
		return first
				+ (flag ? other ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb : c);
	}
}
// === end ===

// === case: rewrap_operator_operand_line_breaks_at_its_level ===
class T {
	boolean m() {
		return 3000000000L > first
				|| cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc
						&& dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd;
	}
}
// === end ===

// === case: rewrap_operator_operand_over_limit_first_left ===
class T {
	long m() {
		return aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa + 3000000000L;
	}
}
// === end ===

// === case: rewrap_operator_operand_over_limit_middle ===
class T {
	long m() {
		return 3000000000L
				+ xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
				+ cc;
	}
}
// === end ===

// === case: rewrap_operator_operator_text_in_string ===
class T {
	String operators() {
		return "a + b && c || d" + 3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}

	String slashes() {
		return "http://x" + 3000000000L
				+ cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}
}
// === end ===

// === case: rewrap_operator_parenthesized_left_operand ===
class T {
	long m() {
		return (3000000000L + first)
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_operator_parenthesized_right_operand ===
class T {
	long m() {
		return first
				+ (3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_operator_parenthesized_whole_left ===
class T {
	long m() {
		return (3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_operator_pattern_matching ===
class T {
	void negated(Object obj) {
		if (!(obj instanceof Holder holder)
				|| holder.count() > 3000000000L + dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd)
			use(obj);
	}

	void record(Object obj) {
		if (obj instanceof Point(var x, var y)
				&& x > 3000000000L + cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc)
			use(y);
	}

	void type(Object obj) {
		if (obj instanceof Holder holder
				&& holder.count() > 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
			use(holder);
	}
}
// === end ===

// === case: rewrap_operator_postfix_operand ===
class T {
	long m() {
		return counter++ + 3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_operator_precedence_a_plus_b_times_c ===
class T {
	long m() {
		return 3000000000L
				+ first * bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_operator_precedence_and_or ===
class T {
	boolean m() {
		return first && 3000000000L > second
				|| bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb && third;
	}
}
// === end ===

// === case: rewrap_operator_precedence_times_kept ===
class T {
	long m() {
		return first * (3000000000L + second)
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb * (third + fourth);
	}
}
// === end ===

// === case: rewrap_operator_relational ===
class T {
	boolean greater() {
		return 3000000000L
				> bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}

	boolean greaterOrEqual() {
		return 3000000000L
				>= cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}

	boolean less() {
		return 3000000000L
				< dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd;
	}

	boolean lessOrEqual() {
		return 3000000000L
				<= eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee;
	}
}
// === end ===

// === case: rewrap_operator_return_greedy_fill ===
class T {
	long m() {
		return first + second + Math.max(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
				+ padding;
	}
}
// === end ===

// === case: rewrap_operator_rhs_after_assignment_break ===
class T {
	void m() {
		accumulated =
				aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
						+ 3000000000L + bbbbbbbbbbbbbbbbbbbb;
		final long total =
				ccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc
						+ 3000000000L + dddddddddddddddddddd;
		use(total);
	}
}
// === end ===

// === case: rewrap_operator_shared_argument_line_left ===
class T {
	void m() {
		use(
				first, 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_operator_shift ===
class T {
	long left() {
		return 3000000000L
				<< bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}

	long right() {
		return 3000000000L
				>> cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}

	long unsignedRight() {
		return 3000000000L
				>>> dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd;
	}
}
// === end ===

// === case: rewrap_operator_sole_lambda_body ===
class T {
	void m() {
		use(x ->
				x + 3000000000L
						+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_operator_sole_ternary_operand ===
class T {
	long m() {
		return first
				+ use(flag
						? 3000000000L
						: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				);
	}
}
// === end ===

// === case: rewrap_operator_string_concat ===
class T {
	String m() {
		return "total: " + 3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_operator_supplementary_before_operator ===
class T {
	String cjk() {
		return "中" + 3000000000L
				+ cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}

	String supplementary() {
		return "𝄞" + 3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_operator_switch_expression_operand_left ===
class T {
	long m(int k) {
		return 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb + switch (k) {
			case 1 -> 1;
			default -> 2;
		};
	}
}
// === end ===

// === case: rewrap_operator_switch_guard ===
class T {
	void m(Object obj) {
		switch (obj) {
			case Long value when value > 3000000000L
					&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb -> use(value);
			default -> use(obj);
		}
	}
}
// === end ===

// === case: rewrap_operator_switch_selector ===
class T {
	void m() {
		switch ("total: " + 3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) {
			case "a" -> use(first);
			default -> use(second);
		}
	}
}
// === end ===

// === case: rewrap_operator_ternary_condition_line ===
class T {
	long m() {
		return 3000000000L > first
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb > ccccccccccccccccccccccccc
				? left
				: right;
	}
}
// === end ===

// === case: rewrap_operator_ternary_operand ===
class T {
	long m() {
		return first
				+ (flag ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_operator_ternary_root_not_broken ===
class T {
	long m() {
		return 3000000000L > first
				? bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				: cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}
}
// === end ===

// === case: rewrap_operator_text_block_lines_left ===
class T {
	String closing() {
		return """
				text
				""" + 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}

	String opening() {
		return cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc + 3000000000L + """
				text
				""";
	}
}
// === end ===

// === case: rewrap_operator_then_operand_split ===
class T {
	long m() {
		return first
				+ use(
						3000000000L,
						bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				)
				+ last;
	}
}
// === end ===

// === case: rewrap_operator_this_super ===
class T extends Base {
	T() {
		this(
				3000000000L
						+ cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc,
				first
		);
	}

	long m() {
		return first + super.second() + 3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_operator_unary_operands ===
class T {
	long complement() {
		return ~3000000000L
				| ~eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee;
	}

	long minusNegated() {
		return 3000000000L
				- -cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}

	long negated() {
		return -3000000000L
				+ -bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}

	long plusPlus() {
		return 3000000000L
				+ +dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd;
	}
}
// === end ===

// === case: rewrap_operator_untouched_left ===
class T {
	long m() {
		return 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_operator_while_condition ===
class T {
	void m() {
		while (3000000000L > first
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
			use(first);
	}
}
// === end ===

// === case: rewrap_operator_yield ===
class T {
	long m(int k) {
		return switch (k) {
			case 1 -> {
				use(k);
				yield 3000000000L
						+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
			}
			default -> 0;
		};
	}
}
// === end ===