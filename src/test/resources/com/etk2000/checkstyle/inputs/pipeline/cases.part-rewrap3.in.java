package com.etk2000.checkstyle.inputs.pipeline;

// === case: rewrap_args_after_text_block_end_deeper_content ===
class T {
	void m() {
		final var text = """
					body %s %s
					""".formatted(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_annotation_nested_left ===
class T {
	@Max(@Range(from = 3000000000l, to = bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
	long value;
}
// === end ===

// === case: rewrap_args_block_lambda_argument_body_left ===
class T {
	void m() {
		accumulator.register(first, () -> { accumulate(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); });
	}
}
// === end ===

// === case: rewrap_args_case_group_label_line ===
class T {
	void m(int value) {
		switch (value) {
			case 1: accumulator.consumeEverything(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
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
				a((LongUnaryOperator) x -> check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
		);
	}
}
// === end ===

// === case: rewrap_args_chain_receiver_before_ternary_argument ===
class T {
	void m() {
		builder.withFirst(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb).register(flag ? first : second);
	}
}
// === end ===

// === case: rewrap_args_chained_constructor_in_expression_left ===
class T {
	void m() {
		accumulator.consumeEverything(new Holder().with(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) + cc);
	}
}
// === end ===

// === case: rewrap_args_chained_constructor_index_left ===
class T {
	void m() {
		foo(new Grid(n).cells[0].sum(3000000000l, bbbbbbbbbbbbbbbbbb, cccccccccccccccccc, dddddddddddddddddd, eeeeeeeeeeeeeeeeeeeeee));
	}
}
// === end ===

// === case: rewrap_args_chained_constructor_parenthesized_left ===
class T {
	void m() {
		accumulator.put("key", (new JSONObject().put("first", 3000000000l)).put("second", bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_chained_constructor_parenthesized_root_left ===
class T {
	void m() {
		foo((new Grid(n)).sum(3000000000l, bbbbbbbbbbbbbbbbbb, cccccccccccccccccc, dddddddddddddddddd, eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee));
	}
}
// === end ===

// === case: rewrap_args_ctor_call_shared_argument_line_splits ===
class T {
	T() {
		this(
				transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), cc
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
			transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), cc
	),
	SECOND(1, 2);

	E(long first, long second) {
		use(first, second);
	}
}
// === end ===

// === case: rewrap_args_enum_constant_with_body ===
enum E {
	FIRST(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) {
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
					""".transform(value -> process(value, 3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_new_shared_argument_line_left ===
class T {
	void m() {
		new Holder(
				transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), cccccccccccccc
		);
	}
}
// === end ===

// === case: rewrap_args_post_delayed_final_multi_declarator ===
class T {
	void m() {
		handler.postDelayed(() -> { final long lo = 3000000000l, hi = bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; }, 100);
	}
}
// === end ===

// === case: rewrap_args_post_delayed_final_multi_declarator_no_initializer ===
class T {
	void m() {
		handler.postDelayed(() -> { final long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; }, 3000000000l);
	}
}
// === end ===

// === case: rewrap_args_put_key_call_left ===
// imports: java.util.List
class T {
	void m() {
		accumulator.put(key(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), List.of());
	}
}
// === end ===

// === case: rewrap_args_shared_argument_line_after_item_left ===
class T {
	void m() {
		accumulator.consumeEverything(
				cccccccccccccc, transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
		);
	}
}
// === end ===

// === case: rewrap_args_side_by_side_last_first ===
class T {
	void m() {
		if (check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) && check(cccccccccc, dddddddddd))
			use(first);
	}
}
// === end ===

// === case: rewrap_args_side_by_side_last_refused ===
class T {
	long m() {
		return (check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) + check(flag ? first : second));
	}
}
// === end ===

// === case: rewrap_args_sole_arrays_as_list ===
class T {
	void m() {
		use(Arrays.asList(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_sole_block_lambda_final_multi_declarator ===
class T {
	void m() {
		run(() -> { final long lo = 3000000000l, hi = bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; });
	}
}
// === end ===

// === case: rewrap_args_sole_block_lambda_final_multi_declarator_no_initializer ===
class T {
	void m() {
		holders.get(3000000000l).run(() -> { final long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; });
	}
}
// === end ===

// === case: rewrap_args_sole_braceless_lambda_body_call_left ===
class T {
	void m() {
		accumulator.consumeEverything(
				a(x -> check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
		);
	}
}
// === end ===

// === case: rewrap_args_sole_call_argument_outer_equal_length ===
class T {
	void m() {
		abcde(transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_sole_call_argument_outer_never_shorter ===
class T {
	void m() {
		ab(transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_sole_call_argument_outer_one_shorter ===
class T {
	void m() {
		abcdef(transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_sole_list_copy_of ===
class T {
	void m() {
		use(List.copyOf(transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)));
	}
}
// === end ===

// === case: rewrap_args_super_shared_argument_line_left ===
class T extends Base {
	T() {
		super(
				transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), cccccccccccccc
		);
	}
}
// === end ===

// === case: rewrap_args_super_sole_lambda ===
class T extends Base {
	T() {
		super(() -> 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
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
						""".formatted(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
		);
	}
}
// === end ===

// === case: rewrap_comment_do_while_while_line ===
class T {
	void m(long total) {
		do ++total;
		while (total < 3000000000l); // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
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
			else if (total > 3000000000l) // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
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
		else if (total > 3000000000l) /* first */ // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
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
		catch (@Max(3000000000l) RuntimeException e) { // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		}
	}
}
// === end ===

// === case: rewrap_comment_escaped_plain_character_moves ===
class T {
	void m(long total) {
		total = 3000000000l + next(); // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww \u0041
	}
}
// === end ===

// === case: rewrap_ternary_among_several_fits ===
class T {
	void m() {
		accumulator.register(first, flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_ternary_among_several_still_long ===
class T {
	void m() {
		accumulator.register(first, flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_ternary_assignment_break_refused ===
class T {
	void m() {
		a = flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_ternary_block_lambda_body_left ===
class T {
	void m() {
		accumulator.register(first, () -> { return flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; });
	}
}
// === end ===

// === case: rewrap_ternary_call_and_in_sole_argument_condition ===
class T {
	void m() {
		accumulator.consumeEverything(check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) && flag ? first : second);
	}
}
// === end ===

// === case: rewrap_ternary_call_chained_in_sole_argument_condition ===
class T {
	void m() {
		accumulator.consumeEverything(check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb).isEmpty() ? first : second);
	}
}
// === end ===

// === case: rewrap_ternary_call_compared_in_multiline_condition_left ===
class T {
	void m() {
		accumulator.consumeEverything(check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) == null
				? first
				: second
		);
	}
}
// === end ===

// === case: rewrap_ternary_call_compared_in_sole_argument_condition ===
class T {
	void m() {
		accumulator.consumeEverything(check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) == null ? first : second);
	}
}
// === end ===

// === case: rewrap_ternary_call_in_branch ===
class T {
	long m() {
		return flag ? transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) : second;
	}
}
// === end ===

// === case: rewrap_ternary_call_in_condition ===
class T {
	long m() {
		return check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) ? first : second;
	}
}
// === end ===

// === case: rewrap_ternary_call_in_sole_argument_branch ===
class T {
	void m() {
		accumulator.consumeEverything(flag ? transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) : second);
	}
}
// === end ===

// === case: rewrap_ternary_call_in_sole_argument_condition ===
class T {
	void m() {
		accumulator.consumeEverything(check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) ? first : second);
	}
}
// === end ===

// === case: rewrap_ternary_call_in_this_argument_condition ===
class T {
	void m() {
		accumulator.register(this, check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) ? first : second);
	}
}
// === end ===

// === case: rewrap_ternary_call_negated_in_sole_argument_condition ===
class T {
	void m() {
		accumulator.consumeEverything(!check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) ? first : second);
	}
}
// === end ===

// === case: rewrap_ternary_chained_constructor_index_left ===
class T {
	void m() {
		foo(new Grid(n).cells[0].sum(flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_ternary_compound_assignment ===
class T {
	void m() {
		accumulated += flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_ternary_declarator_break_refused ===
class T {
	int a = flag ? first(3000000000l) : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
}
// === end ===

// === case: rewrap_ternary_for_header_left ===
class T {
	void m() {
		for (var i = flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; i < n; ++i)
			use(i);
	}
}
// === end ===

// === case: rewrap_ternary_inside_expression_left ===
class T {
	long m() {
		return (first + (flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_ternary_lambda_body_left ===
class T {
	void m() {
		final LongSupplier supplier = () -> flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_ternary_nested_false_branch ===
class T {
	long m() {
		return flag ? 3000000000l : other ? bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb : cccccccccc;
	}
}
// === end ===

// === case: rewrap_ternary_nested_in_unwrapped_outer_left ===
class T {
	long m() {
		return (first + (flag ? other ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb : c));
	}
}
// === end ===

// === case: rewrap_ternary_nested_true_branch ===
class T {
	long m() {
		return flag ? other ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb : cc;
	}
}
// === end ===

// === case: rewrap_ternary_parenthesized_condition ===
class T {
	long m() {
		return (first > second) ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_ternary_postfix_false_branch ===
class T {
	long m() {
		return flag ? 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb : counter++;
	}
}
// === end ===

// === case: rewrap_ternary_r_id ===
class T {
	void m() {
		accumulator.register(R.id.button, flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_ternary_return ===
class T {
	long m() {
		return flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_ternary_return_assignment_left ===
class T {
	long m() {
		return accumulated = flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument ===
class T {
	void m() {
		accumulator.consumeEverything(flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_after_text_block_end ===
class T {
	void m() {
		final var text = """
				hello %s
				""".formatted(flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_after_text_block_end_deeper_content ===
class T {
	void m() {
		final var text = """
					hello %s
					""".formatted(flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_ctor_call ===
class T {
	T() {
		this(flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}

	T(long value) {
		use(value);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_enum_constant ===
enum E {
	FIRST(flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb),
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
				a(x -> log(flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
		);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_in_non_last_argument_left ===
class T {
	void m() {
		a(log(flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), b);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_new ===
class T {
	void m() {
		new Holder(flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_ternary_sole_argument_super ===
class T extends Base {
	T() {
		super(flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_ternary_spread_argument_shared_line_left ===
class T {
	void m() {
		accumulator.consumeEverything(
				flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, cccccccccccccc
		);
	}
}
// === end ===

// === case: rewrap_ternary_this ===
class T {
	void m() {
		accumulator.register(this, flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_ternary_yield_left ===
class T {
	long m(int value) {
		return switch (value) {
			case 1 -> {
				yield flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
			}
			default -> 0;
		};
	}
}
// === end ===

// === case: rewrap_try_existing_resource_stays ===
class T {
	void m() throws Exception {
		try (java.util.Collections.resourceaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa) {
			use(1);
		}
	}
}
// === end ===

// === case: rewrap_try_single_resource_and_while_condition_split_inward ===
class T {
	void m() throws Exception {
		try (var resource = open(3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)) {
			use(resource);
		}
		while ((count = next(3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)) > 0)
			use(count);
	}
}
// === end ===

// === case: rewrap_try_single_resource_two_inner_calls ===
class T {
	void m() throws Exception {
		try (var resource = open(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) + check(flag ? first : second)) {
			use(resource);
		}
	}
}
// === end ===

// === case: rewrap_try_two_resources ===
class T {
	void m() throws Exception {
		try (var first = open(3000000000l); var second = open(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)) {
			use(first, second);
		}
	}
}
// === end ===

// === case: rewrap_try_two_resources_fit_shared_line ===
class T {
	void m() throws Exception {
		try (var first = open(3000000000l);                    var second = open(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)) {
			use(first, second);
		}
	}
}
// === end ===

// === case: rewrap_try_two_resources_trailing_semicolon ===
class T {
	void m() throws Exception {
		try (var first = open(3000000000l); var second = open(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);) {
			use(first, second);
		}
	}
}
// === end ===