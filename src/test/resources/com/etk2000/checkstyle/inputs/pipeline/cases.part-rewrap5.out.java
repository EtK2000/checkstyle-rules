package com.etk2000.checkstyle.inputs.pipeline;

// === case: rewrap_args_new_parenthesized_outer ===
class T {
	Object m() {
		return (outer).new Inner(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, cccccc
		);
	}
}
// === end ===

// === case: rewrap_args_super_parenthesized_outer ===
class T extends Outer.Base {
	T(Outer outer) {
		(outer).super(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, cccccc
		);
	}
}
// === end ===

// === case: rewrap_args_super_parenthesized_outer_call ===
class T extends Outer.Base {
	T(Outer outer) {
		(find(outer, flag)).super(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, cccccc
		);
	}
}
// === end ===

// === case: rewrap_args_super_parenthesized_outer_cast ===
class T extends Outer.Base {
	T(Outer outer) {
		((Outer) outer.next).super(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, cccccc
		);
	}
}
// === end ===

// === case: rewrap_args_super_parenthesized_outer_ternary ===
class T extends Outer.Base {
	T(Outer first, Outer second) {
		(flag ? first : second).super(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, cccccc
		);
	}
}
// === end ===

// === case: rewrap_args_super_qualified ===
class T extends Outer.Base {
	T(Outer outer) {
		outer.super(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, cccccc
		);
	}
}
// === end ===

// === case: rewrap_arrow_body_operators ===
class T {
	boolean m(int k) {
		return switch (k) {
			case 1 -> check(3000000000L) && bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
					&& !check(second, third);
			case 2 -> check(3000000000L) && bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
					&& check(second, third)
					&& last;
			default -> flag;
		};
	}

	long total(int k) {
		return switch (k) {
			case 1 -> 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
					+ first(second, third);
			default -> 1;
		};
	}
}
// === end ===

// === case: rewrap_assign_call_split_directly ===
class T {
	private final long total = transform(
			3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
	);

	void m() {
		accumulated += transform(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
		final var built = builder.withFirst(3000000000L).withSecond(
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
		use(built);
	}
}
// === end ===

// === case: rewrap_assign_chained_first_operand ===
class T {
	void m() {
		accumulated =
				total = transform(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
						+ last;
		accumulated = total = transform(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		) + last;
		final var sum = accumulated = transform(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		) + last;
	}
}
// === end ===

// === case: rewrap_assign_ternary_fits_after_break ===
class T {
	long value =
			flag ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
}
// === end ===

// === case: rewrap_chain_all_tiny_arguments_widest_first ===
class T {
	long m(int k) {
		return bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb.withFirst(
				3000000000L
		).withSecond(flag);
	}
}
// === end ===

// === case: rewrap_class_annotation_values ===
@Allowed(
		!(3000000000L > first
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
)
@Maxima(
		3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
)
class T {
	long value;
}
// === end ===

// === case: rewrap_comparison_tail_call_split ===
class T {
	long m(int k) {
		if (check(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		) < 0)
			use(k);
		return check(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		) != null;
	}
}
// === end ===

// === case: rewrap_comparison_tail_chain ===
class T {
	void m(int k) {
		if (clean(
				compact(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
		).indexOf('=') < 0)
			use(k);
	}
}
// === end ===

// === case: rewrap_comparison_tail_left ===
class T {
	void m(int k) {
		if (3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb > 0)
			use(k);
	}
}
// === end ===

// === case: rewrap_comparison_tail_operand ===
class T {
	long m(int k) {
		return flag
				&& check(
						3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				) < 0;
	}
}
// === end ===

// === case: rewrap_condition_continued_led_by_operator ===
class T {
	void m(int k) {
		if (first
				|| check(3000000000L) || bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				|| check(second, third)
				|| last)
			use(k);
	}
}
// === end ===

// === case: rewrap_condition_continued_statements ===
class T {
	boolean m(int k) {
		if (check(3000000000L) || bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				|| check(second, third)
				|| last)
			use(k);
		while (check(3000000000L) && bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				&& check(second, third)
				|| last)
			use(k);
		return check(3000000000L) || bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				|| check(second, third)
				|| last;
	}
}
// === end ===

// === case: rewrap_for_header_calls_left ===
class T {
	void m(int k) {
		for (var i = 0L; i < k; i = next(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
			use(i);
		for (var i = 0L; check(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); ++i)
			use(i);
		for (var i : collect(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
			use(i);
	}
}
// === end ===

// === case: rewrap_for_header_ternary_argument_wraps ===
class T {
	void m(int k) {
		for (var i = start(flag
				? 3000000000L
				: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		); i < k; ++i)
			use(i);
	}
}
// === end ===

// === case: rewrap_guard_anonymous_class_fields ===
class T {
	void m(Object obj) {
		switch (obj) {
			case Long value when matches(new Filter() {
				final boolean loose = !(enabled
						&& check(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
			}) -> use(value);
			case String text when matches(new Filter() {
				final boolean strict = enabled
						&& check(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
			}) -> use(text);
			default -> use(obj);
		}
	}
}
// === end ===

// === case: rewrap_guard_block_lambda_lines ===
class T {
	void m(Object obj) {
		switch (obj) {
			case Long value when names.stream().anyMatch(name -> {
				log(name);
				return !(enabled
						&& check(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
			}) -> use(value);
			case String text when names.stream().anyMatch(name -> {
				log(name);
				return enabled
						&& check(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
			}) -> use(text);
			default -> use(obj);
		}
	}
}
// === end ===

// === case: rewrap_guard_group_body_call_first ===
class T {
	void m(Object obj) {
		switch (obj) {
			case String text when !(enabled && known) -> use(
					3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
			);
			default -> use(obj);
		}
	}
}
// === end ===

// === case: rewrap_guard_group_long_guard ===
class T {
	void m(Object obj) {
		switch (obj) {
			case Long value when !(value > 3000000000L && bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) -> use(
					value
			);
			case Long value when !(value > 3000000000L
					&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) -> use(value);
			default -> use(obj);
		}
	}
}
// === end ===

// === case: rewrap_guard_group_without_body_call ===
class T {
	long m(Object obj) {
		return switch (obj) {
			case Long value when !(value > 3000000000L
					&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) -> first;
			case String text when !(enabled
					&& check(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)) -> first;
			default -> last;
		};
	}
}
// === end ===

// === case: rewrap_guard_plain_body_call_first ===
class T {
	void m(Object obj) {
		switch (obj) {
			case String text when enabled && known -> use(
					3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
			);
			default -> use(obj);
		}
	}
}
// === end ===

// === case: rewrap_inner_comparison_left ===
class T {
	void m(int k) {
		if (!(3000000000L < bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
			use(k);
	}
}
// === end ===

// === case: rewrap_inner_logical_argument_line ===
class T {
	void m(int k) {
		use(
				!(check(3000000000L)
						&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb),
				flag
		);
	}
}
// === end ===

// === case: rewrap_inner_logical_call_too_long ===
class T {
	void m(int k) {
		if (!(flag
				&& check(
						3000000000L,
						bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				)))
			use(k);
	}
}
// === end ===

// === case: rewrap_inner_logical_calls_side_by_side ===
class T {
	void m(int k) {
		if (!(check(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
				&& check(flag ? first : second)))
			use(first);
	}
}
// === end ===

// === case: rewrap_inner_logical_conditions ===
class T {
	long m(int k) {
		if (!(check(3000000000L)
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
			use(k);
		while (!(check(3000000000L)
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
			use(k);
		do {
			use(first);
			use(second);
		} while (!(check(3000000000L)
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
		return !(check(3000000000L)
				&& bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
				? 1
				: 2;
	}
}
// === end ===

// === case: rewrap_inner_logical_long_tail ===
class T {
	long m(int k) {
		return switch (k) {
			case 1 -> {
				log();
				yield !(enabled
						&& known) ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
			}
			case 2 -> {
				log();
				yield !(enabled && known) ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
			}
			default -> last;
		};
	}
}
// === end ===

// === case: rewrap_inner_logical_long_tail_call_splits ===
class T {
	String m() {
		assert !(enabled && known) : describe(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
		return "x"
				+ ((enabled && known) ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
				+ ".";
	}
}
// === end ===

// === case: rewrap_inner_logical_long_tail_left ===
class T {
	void m() {
		assert !(enabled && known) : 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_inner_logical_nested ===
class T {
	long m(int k) {
		return flag
				&& (check(3000000000L)
						|| (bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
								&& cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc));
	}
}
// === end ===

// === case: rewrap_inner_logical_short_comparison_tail ===
class T {
	boolean m(int k) {
		if (check(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		) != (first || second))
			use(k);
		if (!(check(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		) != (first || second)))
			use(k);
		return check(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
				!= (second || others);
	}

	boolean n() {
		return flag
				&& check(
						3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				) != (first || second);
	}
}
// === end ===

// === case: rewrap_inner_logical_short_comparison_tail_left ===
class T {
	void m(int k) {
		if (3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb != (first || second))
			use(k);
	}
}
// === end ===

// === case: rewrap_multiline_header_else_if_call ===
class T {
	long m(int k) {
		if (flag)
			return 1;
		else if (first
				&& other) {
			return transform(
					3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
			);
		}
		return 2;
	}
}
// === end ===

// === case: rewrap_multiline_header_for ===
class T {
	void m(int k) {
		for (var i = 0;
				i < k; ++i) {
			accumulated = 3000000000L
					+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		}
	}
}
// === end ===

// === case: rewrap_multiline_header_if ===
class T {
	void m(int k) {
		if (flag
				&& other) {
			accumulated = 3000000000L
					+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		}
	}
}
// === end ===

// === case: rewrap_multiline_header_rewrapped_too ===
class T {
	void m(int k) {
		if (check(3000000000L) || bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				|| check(second, third)
				|| last) {
			accumulated = 3000000000L
					+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		}
	}
}
// === end ===

// === case: rewrap_multiline_header_while ===
class T {
	void m(int k) {
		while (flag
				&& other) {
			accumulated = 3000000000L
					+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		}
	}
}
// === end ===

// === case: rewrap_ternary_argument_logical_condition ===
class T {
	void m() {
		builder.withSource(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		).withMode(enabled && known ? first : second);
		builder.withSource(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		).withMode(enabled && check(known) ? first : second);
		accumulator.consumeEverything(
				pick(enabled && known ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
		);
		accumulator.consumeEverything(enabled && known
				? 3000000000L
				: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_ternary_logical_condition_first ===
class T {
	long m(int k) {
		return (first || check(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
				? cccccccccccccccccccc
				: dddddddddd;
	}
}
// === end ===

// === case: rewrap_ternary_short_call_condition_first ===
class T {
	long m(int k) {
		total = check(3000000000L) == first
				? bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				: cccccccccccccccccccccccccccccccc;
		return check(3000000000L) == first
				? bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				: cccccccccccccccccccccccccccccccc;
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_chain_condition ===
class T {
	void m() {
		take(pick(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, first).equals(first)
				? first
				: second
		);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_parenthesized_condition ===
class T {
	void m() {
		take((check(3000000000L) && bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
				? first
				: second
		);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_super_parenthesized_outer ===
class T extends Outer.Base {
	T(Outer outer) {
		(outer).super(flag
				? 3000000000L
				: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===