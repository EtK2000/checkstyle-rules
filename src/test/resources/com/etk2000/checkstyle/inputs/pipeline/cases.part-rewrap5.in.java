package com.etk2000.checkstyle.inputs.pipeline;

// === case: rewrap_arrow_body_operators ===
class T {
	boolean m(int k) {
		return switch (k) {
			case 1 -> check(3000000000l) && bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb && !check(second, third);
			case 2 -> check(3000000000l) && bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb && check(second, third)
					&& last;
			default -> flag;
		};
	}

	long total(int k) {
		return switch (k) {
			case 1 -> 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb + first(second, third);
			default -> 1;
		};
	}
}
// === end ===

// === case: rewrap_assign_call_split_directly ===
class T {
	private final long total = transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);

	void m() {
		accumulated += transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
		final var built = builder.withFirst(3000000000l).withSecond(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
		use(built);
	}
}
// === end ===

// === case: rewrap_assign_ternary_fits_after_break ===
class T {
	long value = flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
}
// === end ===

// === case: rewrap_chain_all_tiny_arguments_widest_first ===
class T {
	long m(int k) {
		return bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb.withFirst(3000000000l).withSecond(flag);
	}
}
// === end ===

// === case: rewrap_comparison_tail_call_split ===
class T {
	long m(int k) {
		if (check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) < 0)
			use(k);
		return check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) != null;
	}
}
// === end ===

// === case: rewrap_comparison_tail_chain ===
class T {
	void m(int k) {
		if (clean(compact(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)).indexOf('=') < 0)
			use(k);
	}
}
// === end ===

// === case: rewrap_comparison_tail_left ===
class T {
	void m(int k) {
		if (3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb > 0)
			use(k);
	}
}
// === end ===

// === case: rewrap_comparison_tail_operand ===
class T {
	long m(int k) {
		return flag && check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) < 0;
	}
}
// === end ===

// === case: rewrap_condition_continued_led_by_operator ===
class T {
	void m(int k) {
		if (first
				|| check(3000000000l) || bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb || check(second, third)
				|| last)
			use(k);
	}
}
// === end ===

// === case: rewrap_condition_continued_statements ===
class T {
	boolean m(int k) {
		if (check(3000000000l) || bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb || check(second, third)
				|| last)
			use(k);
		while (check(3000000000l) && bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb && check(second, third)
				|| last)
			use(k);
		return check(3000000000l) || bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb || check(second, third)
				|| last;
	}
}
// === end ===

// === case: rewrap_for_header_calls_left ===
class T {
	void m(int k) {
		for (var i = 0L; i < k; i = next(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
			use(i);
		for (var i = 0L; check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); ++i)
			use(i);
		for (var i : collect(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
			use(i);
	}
}
// === end ===

// === case: rewrap_for_header_ternary_argument_wraps ===
class T {
	void m(int k) {
		for (var i = start(flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); i < k; ++i)
			use(i);
	}
}
// === end ===

// === case: rewrap_inner_comparison_left ===
class T {
	void m(int k) {
		if (!(3000000000l < bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
			use(k);
	}
}
// === end ===

// === case: rewrap_inner_logical_argument_line ===
class T {
	void m(int k) {
		use(!(check(3000000000l) && bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), flag);
	}
}
// === end ===

// === case: rewrap_inner_logical_call_too_long ===
class T {
	void m(int k) {
		if (!(flag && check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)))
			use(k);
	}
}
// === end ===

// === case: rewrap_inner_logical_calls_side_by_side ===
class T {
	void m(int k) {
		if (!(check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) && check(flag ? first : second)))
			use(first);
	}
}
// === end ===

// === case: rewrap_inner_logical_conditions ===
class T {
	long m(int k) {
		if (!(check(3000000000l) && bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
			use(k);
		while (!(check(3000000000l) && bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
			use(k);
		do {
			use(first);
			use(second);
		} while (!(check(3000000000l) && bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
		return !(check(3000000000l) && bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) ? 1 : 2;
	}
}
// === end ===

// === case: rewrap_inner_logical_nested ===
class T {
	long m(int k) {
		return flag && (check(3000000000l) || (bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb && cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc));
	}
}
// === end ===

// === case: rewrap_multiline_header_else_if_call ===
class T {
	long m(int k) {
		if (flag)
			return 1;
		else if (first
				&& other)
			return transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
		return 2;
	}
}
// === end ===

// === case: rewrap_multiline_header_for ===
class T {
	void m(int k) {
		for (var i = 0;
				i < k; ++i)
			accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_multiline_header_if ===
class T {
	void m(int k) {
		if (flag
				&& other)
			accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_multiline_header_rewrapped_too ===
class T {
	void m(int k) {
		if (check(3000000000l) || bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb || check(second, third)
				|| last)
			accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_multiline_header_while ===
class T {
	void m(int k) {
		while (flag
				&& other)
			accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_ternary_logical_condition_first ===
class T {
	long m(int k) {
		return (first || check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)) ? cccccccccccccccccccc : dddddddddd;
	}
}
// === end ===

// === case: rewrap_ternary_short_call_condition_first ===
class T {
	long m(int k) {
		total = check(3000000000l) == first ? bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb : cccccccccccccccccccccccccccccccc;
		return check(3000000000l) == first ? bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb : cccccccccccccccccccccccccccccccc;
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_chain_condition ===
class T {
	void m() {
		take(pick(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, first).equals(first) ? first : second);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_parenthesized_condition ===
class T {
	void m() {
		take((check(3000000000l) && bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) ? first : second);
	}
}
// === end ===