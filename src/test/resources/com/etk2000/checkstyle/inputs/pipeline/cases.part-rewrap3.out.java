package com.etk2000.checkstyle.inputs.pipeline;

// === case: rewrap_args_after_text_block_end_deeper_content ===
class T {
	void m() {
		final var text = """
					body %s %s
					""".formatted(
				3000000000L,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_annotation_nested_left ===
class T {
	@Max(@Range(from = 3000000000L, to = bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
	long value;
}
// === end ===

// === case: rewrap_args_block_lambda_argument_body_left ===
class T {
	void m() {
		accumulator.register(
				first,
				() -> { accumulate(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); }
		);
	}
}
// === end ===

// === case: rewrap_args_case_group_label_line ===
class T {
	void m(int value) {
		switch (value) {
			case 1: accumulator.consumeEverything(
					3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
			);
			case 2:
				use(value);
				break;

			default:
				use(0);
		}
	}
}
// === end ===

// === case: rewrap_args_cast_lambda_body_call_splits ===
class T {
	void m() {
		accumulator.consumeEverything(
				a((LongUnaryOperator) x -> check(
						3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				))
		);
	}
}
// === end ===

// === case: rewrap_args_chain_receiver_before_ternary_argument ===
class T {
	void m() {
		builder.withFirst(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		).register(flag ? first : second);
	}
}
// === end ===

// === case: rewrap_args_chained_constructor_in_expression_left ===
class T {
	void m() {
		accumulator.consumeEverything(new Holder().with(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) + cc);
	}
}
// === end ===

// === case: rewrap_args_chained_constructor_index_left ===
class T {
	void m() {
		foo(new Grid(n).cells[0].sum(3000000000L, bbbbbbbbbbbbbbbbbb, cccccccccccccccccc, dddddddddddddddddd, eeeeeeeeeeeeeeeeeeeeee));
	}
}
// === end ===

// === case: rewrap_args_chained_constructor_parenthesized_left ===
class T {
	void m() {
		accumulator.put("key", (new JSONObject().put("first", 3000000000L)).put("second", bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_chained_constructor_parenthesized_root_left ===
class T {
	void m() {
		foo((new Grid(n)).sum(3000000000L, bbbbbbbbbbbbbbbbbb, cccccccccccccccccc, dddddddddddddddddd, eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee));
	}
}
// === end ===

// === case: rewrap_args_ctor_call_shared_argument_line_splits ===
class T {
	T() {
		this(
				transform(
						3000000000L,
						bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				), cc
		);
	}

	T(long first, long second) {
		use(first, second);
	}
}
// === end ===

// === case: rewrap_args_enum_constant_shared_argument_line_splits ===
enum E {
	FIRST(
			transform(
					3000000000L,
					bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
			), cc
	),
	SECOND(1, 2);

	E(long first, long second) {
		use(first, second);
	}
}
// === end ===

// === case: rewrap_args_enum_constant_with_body ===
enum E {
	FIRST(
			3000000000L,
			bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
	) {
		@Override
		long value() {
			return 1;
		}
	},
	SECOND(1, 2);

	E(long first, long second) {
		use(first, second);
	}

	long value() {
		return 0;
	}
}
// === end ===

// === case: rewrap_args_lambda_after_text_block_end_deeper_content ===
class T {
	void m() {
		final var text = """
					hello
					""".transform(value ->
				process(
						value,
						3000000000L,
						bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				)
		);
	}
}
// === end ===

// === case: rewrap_args_new_shared_argument_line_left ===
class T {
	void m() {
		new Holder(
				transform(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), cccccccccccccc
		);
	}
}
// === end ===

// === case: rewrap_args_post_delayed_final_multi_declarator ===
class T {
	void m() {
		handler.postDelayed(() -> {
			final long lo = 3000000000L, hi = bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		}, 100);
	}
}
// === end ===

// === case: rewrap_args_post_delayed_final_multi_declarator_no_initializer ===
class T {
	void m() {
		handler.postDelayed(() -> {
			final long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		}, 3000000000L);
	}
}
// === end ===

// === case: rewrap_args_put_key_call_left ===
// imports: java.util.List
class T {
	void m() {
		accumulator.put(key(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), List.of());
	}
}
// === end ===

// === case: rewrap_args_shared_argument_line_after_item_left ===
class T {
	void m() {
		accumulator.consumeEverything(
				cccccccccccccc, transform(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
		);
	}
}
// === end ===

// === case: rewrap_args_side_by_side_last_first ===
class T {
	void m() {
		if (check(
				3000000000L,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		) && check(
				cccccccccc, dddddddddd
		))
			use(first);
	}
}
// === end ===

// === case: rewrap_args_side_by_side_last_refused ===
class T {
	long m() {
		return (check(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		) + check(flag ? first : second));
	}
}
// === end ===

// === case: rewrap_args_sole_arrays_as_list ===
class T {
	void m() {
		use(Arrays.asList(
				3000000000L,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		));
	}
}
// === end ===

// === case: rewrap_args_sole_block_lambda_final_multi_declarator ===
class T {
	void m() {
		run(() -> {
			final long lo = 3000000000L, hi = bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		});
	}
}
// === end ===

// === case: rewrap_args_sole_block_lambda_final_multi_declarator_no_initializer ===
class T {
	void m() {
		holders.get(3000000000L).run(() -> {
			final long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		});
	}
}
// === end ===

// === case: rewrap_args_sole_braceless_lambda_body_call_left ===
class T {
	void m() {
		accumulator.consumeEverything(
				a(x -> check(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
		);
	}
}
// === end ===

// === case: rewrap_args_sole_call_argument_outer_equal_length ===
class T {
	void m() {
		abcde(transform(
				3000000000L,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		));
	}
}
// === end ===

// === case: rewrap_args_sole_call_argument_outer_never_shorter ===
class T {
	void m() {
		ab(transform(
				3000000000L,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		));
	}
}
// === end ===

// === case: rewrap_args_sole_call_argument_outer_one_shorter ===
class T {
	void m() {
		abcdef(
				transform(
						3000000000L,
						bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				)
		);
	}
}
// === end ===

// === case: rewrap_args_sole_list_copy_of ===
class T {
	void m() {
		use(List.copyOf(
				transform(
						3000000000L,
						bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				)
		));
	}
}
// === end ===

// === case: rewrap_args_super_shared_argument_line_left ===
class T extends Base {
	T() {
		super(
				transform(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), cccccccccccccc
		);
	}
}
// === end ===

// === case: rewrap_args_super_sole_lambda ===
class T extends Base {
	T() {
		super(() ->
				3000000000L
						+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_text_block_argument_line ===
class T {
	void m() {
		use(
				first,
				"""
						body %s %s
						""".formatted(
						3000000000L,
						bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				)
		);
	}
}
// === end ===

// === case: rewrap_comment_do_while_while_line ===
class T {
	void m(long total) {
		// wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		do ++total;
		while (total < 3000000000L);
	}
}
// === end ===

// === case: rewrap_comment_else_if_nested_in_catch ===
class T {
	void m(long total) {
		try {
			use(1);
		}
		catch (RuntimeException e) {
			if (total > 9)
				use(2);
			// wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
			else if (total > 3000000000L)
				use(3);
		}
	}
}
// === end ===

// === case: rewrap_comment_else_if_two_trailing ===
class T {
	void m(long total) {
		if (total > 9)
			use(1);
		/* first */
		// wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		else if (total > 3000000000L)
			use(2);
	}
}
// === end ===

// === case: rewrap_comment_empty_catch ===
class T {
	void m() {
		try {
			use(1);
		}
		// wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		catch (@Max(3000000000L) RuntimeException e) {
		}
	}
}
// === end ===

// === case: rewrap_comment_escaped_plain_character_moves ===
class T {
	void m(long total) {
		// wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww \u0041
		total = 3000000000L + next();
	}
}
// === end ===

// === case: rewrap_ternary_among_several_fits ===
class T {
	void m() {
		accumulator.register(
				first, flag ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_ternary_among_several_still_long ===
class T {
	void m() {
		accumulator.register(
				first,
				flag
						? 3000000000L
						: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_ternary_assignment_break_refused ===
class T {
	void m() {
		a = flag
				? 3000000000L
				: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_ternary_block_lambda_body_left ===
class T {
	void m() {
		accumulator.register(
				first,
				() -> { return flag ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; }
		);
	}
}
// === end ===

// === case: rewrap_ternary_call_and_in_sole_argument_condition ===
class T {
	void m() {
		accumulator.consumeEverything(check(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) && flag
				? first
				: second
		);
	}
}
// === end ===

// === case: rewrap_ternary_call_chained_in_sole_argument_condition ===
class T {
	void m() {
		accumulator.consumeEverything(check(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb).isEmpty()
				? first
				: second
		);
	}
}
// === end ===

// === case: rewrap_ternary_call_compared_in_multiline_condition_left ===
class T {
	void m() {
		accumulator.consumeEverything(check(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) == null
				? first
				: second
		);
	}
}
// === end ===

// === case: rewrap_ternary_call_compared_in_sole_argument_condition ===
class T {
	void m() {
		accumulator.consumeEverything(check(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) == null
				? first
				: second
		);
	}
}
// === end ===

// === case: rewrap_ternary_call_in_branch ===
class T {
	long m() {
		return flag
				? transform(
						3000000000L,
						bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				)
				: second;
	}
}
// === end ===

// === case: rewrap_ternary_call_in_condition ===
class T {
	long m() {
		return check(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		) ? first : second;
	}
}
// === end ===

// === case: rewrap_ternary_call_in_sole_argument_branch ===
class T {
	void m() {
		accumulator.consumeEverything(flag
				? transform(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
				: second
		);
	}
}
// === end ===

// === case: rewrap_ternary_call_in_sole_argument_condition ===
class T {
	void m() {
		accumulator.consumeEverything(check(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		) ? first : second);
	}
}
// === end ===

// === case: rewrap_ternary_call_in_this_argument_condition ===
class T {
	void m() {
		accumulator.register(this, check(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		) ? first : second);
	}
}
// === end ===

// === case: rewrap_ternary_call_negated_in_sole_argument_condition ===
class T {
	void m() {
		accumulator.consumeEverything(!check(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		) ? first : second);
	}
}
// === end ===

// === case: rewrap_ternary_chained_constructor_index_left ===
class T {
	void m() {
		foo(new Grid(n).cells[0].sum(flag ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_ternary_compound_assignment ===
class T {
	void m() {
		accumulated += flag
				? 3000000000L
				: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_ternary_declarator_break_refused ===
class T {
	int a = flag
			? first(3000000000L)
			: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
}
// === end ===

// === case: rewrap_ternary_for_header_left ===
class T {
	void m() {
		for (var i = flag ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; i < n; ++i)
			use(i);
	}
}
// === end ===

// === case: rewrap_ternary_inside_expression_left ===
class T {
	long m() {
		return (first + (flag ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_ternary_lambda_body_left ===
class T {
	void m() {
		final LongSupplier supplier =
				() -> flag ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_ternary_nested_false_branch ===
class T {
	long m() {
		return flag
				? 3000000000L
				: other
						? bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
						: cccccccccc;
	}
}
// === end ===

// === case: rewrap_ternary_nested_in_unwrapped_outer_left ===
class T {
	long m() {
		return (first + (flag ? other ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb : c));
	}
}
// === end ===

// === case: rewrap_ternary_nested_true_branch ===
class T {
	long m() {
		return flag
				? other
						? 3000000000L
						: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				: cc;
	}
}
// === end ===

// === case: rewrap_ternary_parenthesized_condition ===
class T {
	long m() {
		return (first > second)
				? 3000000000L
				: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_ternary_postfix_false_branch ===
class T {
	long m() {
		return flag
				? 3000000000L
						+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				: counter++;
	}
}
// === end ===

// === case: rewrap_ternary_r_id ===
class T {
	void m() {
		accumulator.register(R.id.button, flag
				? 3000000000L
				: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_ternary_return ===
class T {
	long m() {
		return flag
				? 3000000000L
				: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_ternary_return_assignment_left ===
class T {
	long m() {
		return accumulated = flag ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument ===
class T {
	void m() {
		accumulator.consumeEverything(flag
				? 3000000000L
				: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_after_text_block_end ===
class T {
	void m() {
		final var text = """
				hello %s
				""".formatted(flag
				? 3000000000L
				: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_after_text_block_end_deeper_content ===
class T {
	void m() {
		final var text = """
					hello %s
					""".formatted(flag
				? 3000000000L
				: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_ctor_call ===
class T {
	T() {
		this(flag
				? 3000000000L
				: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}

	T(long value) {
		use(value);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_enum_constant ===
enum E {
	FIRST(flag
			? 3000000000L
			: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
	),
	SECOND(1);

	E(long value) {
		use(value);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_in_lambda_body_left ===
class T {
	void m() {
		accumulator.consumeEverything(
				a(x -> log(flag ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
		);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_in_non_last_argument_left ===
class T {
	void m() {
		a(log(flag ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), b);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_new ===
class T {
	void m() {
		new Holder(flag
				? 3000000000L
				: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_super ===
class T extends Base {
	T() {
		super(flag
				? 3000000000L
				: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_ternary_spread_argument_shared_line_left ===
class T {
	void m() {
		accumulator.consumeEverything(
				flag ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, cccccccccccccc
		);
	}
}
// === end ===

// === case: rewrap_ternary_this ===
class T {
	void m() {
		accumulator.register(this, flag
				? 3000000000L
				: bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_ternary_yield_left ===
class T {
	long m(int value) {
		return switch (value) {
			case 1 -> {
				yield flag ? 3000000000L : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
			}
			default -> 0;
		};
	}
}
// === end ===

// === case: rewrap_try_existing_resource_stays ===
// imports: java.util.Collections

class T {
	void m() throws Exception {
		try (Collections.resourceaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa) {
			use(1);
		}
	}
}
// === end ===

// === case: rewrap_try_single_resource_and_while_condition_split_inward ===
class T {
	void m() throws Exception {
		try (var resource = open(
				3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		)) {
			use(resource);
		}
		while ((count = next(
				3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		)) > 0)
			use(count);
	}
}
// === end ===

// === case: rewrap_try_single_resource_two_inner_calls ===
class T {
	void m() throws Exception {
		try (var resource = open(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		) + check(flag ? first : second)) {
			use(resource);
		}
	}
}
// === end ===

// === case: rewrap_try_two_resources ===
class T {
	void m() throws Exception {
		try (
				var first = open(3000000000L);
				var second = open(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
		) {
			use(first, second);
		}
	}
}
// === end ===

// === case: rewrap_try_two_resources_fit_shared_line ===
class T {
	void m() throws Exception {
		try (
				var first = open(3000000000L); var second = open(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
		) {
			use(first, second);
		}
	}
}
// === end ===

// === case: rewrap_try_two_resources_trailing_semicolon ===
class T {
	void m() throws Exception {
		try (
				var first = open(3000000000L);
				var second = open(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
		) {
			use(first, second);
		}
	}
}
// === end ===