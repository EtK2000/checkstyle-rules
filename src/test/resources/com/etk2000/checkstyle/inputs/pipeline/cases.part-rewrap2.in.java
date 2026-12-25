package com.etk2000.checkstyle.inputs.pipeline;

// === case: rewrap_args_after_text_block_end ===
class T {
	String text = """
			body %s %s
			""".formatted(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
}
// === end ===

// === case: rewrap_args_annotation_pairs ===
class T {
	@Max(value = 3000000000l, other = bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
	long value;
}
// === end ===

// === case: rewrap_args_call_statement ===
class T {
	void m() {
		consumeEverythingAccumulatedSoFarIntoTheTargetBufferAndFlushIt(3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_chain_continuation_led_by_dot ===
class T {
	void m() {
		builder
				.withFirst(aaaaaaaaaaaaaaaaaaaa)
				.withSecond(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_chain_first_call_second_round ===
class T {
	void m() {
		builder.withFirst(aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, 3000000000l).withSecond(bbbbbbbbbbbbbbbbbbbb, cccccccccccccccccccc);
	}
}
// === end ===

// === case: rewrap_args_chain_last_call_only ===
class T {
	void m() {
		builder.withFirst(aaaaaaaaaaaaaaaaaaaa).withSecond(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_chain_type_witness ===
class T {
	void m() {
		builder.withFirst(aaaaaaaaaaaaaaaaaaaa).<Long>withSecond(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_chained_constructor ===
class T {
	void m() {
		accumulator.put("key", new JSONObject().put("first", 3000000000l).put("second", bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_chained_constructor_call_resplit ===
class T {
	void m() {
		accumulator.put("key", new JSONObject().put("first", 3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_comment_directive_stays ===
class T {
	void m() {
		accumulator.consumeEverything(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); // NOSONAR
	}
}
// === end ===

// === case: rewrap_args_comment_label_blocks ===
class T {
	void m() {
		accumulator.consumeEverything(/* limit= */ 3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_comment_moved_then_split ===
class T {
	void m() {
		accumulator.consumeEverything(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); // why
	}
}
// === end ===

// === case: rewrap_args_compute_if_absent ===
class T {
	void m() {
		accumulator.computeIfAbsent(key, k -> { return transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); });
	}
}
// === end ===

// === case: rewrap_args_continuation_one_line_at_budget ===
class T {
	void m() {
		accumulator.consumeEverything(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_continuation_one_over_per_line ===
class T {
	void m() {
		accumulator.consumeEverything(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_control_conditions ===
class T {
	void m(int k) {
		if (check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
			use(k);
		for (var i = start(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); i < k; ++i)
			use(i);
		switch (select(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)) {
			case 1 -> use(k);
			default -> use(0);
		}
		do use(k);
		while (check(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_ctor_call_this ===
class T {
	T() {
		this(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}

	T(long first, long second) {
		use(first, second);
	}
}
// === end ===

// === case: rewrap_args_declarators_win ===
class T {
	long first = transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), second = transform(cccccccccccccccccc, dd);
}
// === end ===

// === case: rewrap_args_delimiters_in_literals ===
class T {
	void m() {
		accumulator.consumeEverything("a, (b)", ',', ')', 3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_enum_constant ===
enum E {
	FIRST(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb),
	SECOND(1, 2);

	E(long first, long second) {
		use(first, second);
	}
}
// === end ===

// === case: rewrap_args_get_quantity_string ===
// imports: android.content.Context
class T {
	void m(Context context) {
		label.setText(context.getResources().getQuantityString(R.plurals.items, 3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_get_string ===
// imports: android.content.Context
class T {
	void m(Context context) {
		label.setText(context.getString(R.string.greeting, 3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_get_string_unknown_receiver ===
class T {
	void m() {
		label.setText(holder.getString(R.string.greeting, 3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_label_refused ===
class T {
	void m() {
		outer: accumulator.consumeEverything(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_map_of ===
// imports: java.util.Map
class T {
	void m() {
		accumulator.consumeEverything(Map.of("first", 3000000000l, "second", bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_nested_inner_resplit ===
class T {
	void m() {
		accumulator.consumeEverything(transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, cc), dd);
	}
}
// === end ===

// === case: rewrap_args_nested_outer_fits ===
class T {
	void m() {
		accumulator.consumeEverything(transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), cc);
	}
}
// === end ===

// === case: rewrap_args_nested_outer_per_line_inner_fits ===
class T {
	void m() {
		accumulator.consumeEverything(transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), cccccccccccccccccccccccccccccc);
	}
}
// === end ===

// === case: rewrap_args_nested_sole_call_outer_first ===
class T {
	void m() {
		accumulator.consumeEverything(transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, cccccccccccccccccccc));
	}
}
// === end ===

// === case: rewrap_args_non_sole_lambda ===
class T {
	void m() {
		accumulator.register(first, () -> 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_non_sole_new ===
class T {
	void m() {
		accumulator.consumeEverything(first, new Holder(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_not_shorter_stays ===
class T {
	void m() {
		apply(3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_post_delayed ===
class T {
	void m() {
		handler.postDelayed(() -> { accumulate(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); }, 100);
	}
}
// === end ===

// === case: rewrap_args_put_new ===
class T {
	void m() {
		accumulator.put("key", new Holder(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_qualified_new ===
class T {
	void m() {
		accumulator.consumeEverything(outer.new Inner(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), cc);
	}
}
// === end ===

// === case: rewrap_args_r_id_lambda ===
class T {
	void m() {
		accumulator.register(R.id.button, () -> 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_rcurly_led_refused ===
class T {
	void m() {
		executor.submit(() -> {
			use(1);
		}).consumeEverything(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_set_of ===
// imports: java.util.Set
class T {
	void m() {
		accumulator.consumeEverything(Set.of(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_shared_argument_line_left ===
class T {
	void m() {
		accumulator.consumeEverything(
				transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), cccccccccccccc
		);
	}
}
// === end ===

// === case: rewrap_args_shorter_wraps ===
class T {
	void m() {
		accept(3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_sole_anonymous_class ===
class T {
	void m() {
		accumulator.consumeEverything(new Holder(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) {
			int count;
		});
	}
}
// === end ===

// === case: rewrap_args_sole_braced_lambda ===
class T {
	void m() {
		accumulator.consumeEverything(() -> { accumulate(3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); });
	}
}
// === end ===

// === case: rewrap_args_sole_lambda ===
class T {
	void m() {
		accumulator.consumeEverything(() -> 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_sole_lambda_body_resplit ===
class T {
	void m() {
		accumulator.register(this, () -> transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_sole_list_of ===
// imports: java.util.List
class T {
	void m() {
		accumulator.consumeEverything(List.of(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_sole_new ===
class T {
	void m() {
		accumulator.consumeEverything(new Holder(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb));
	}
}
// === end ===

// === case: rewrap_args_super_one_never_shorter ===
class T extends Base {
	T() {
		super(3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_super_two ===
class T extends Base {
	T() {
		super(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_supplementary_at_budget ===
class T {
	void m() {
		accumulator.consumeEverything("𝄞", 3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_supplementary_one_over ===
class T {
	void m() {
		accumulator.consumeEverything("𝄞", 3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_switch_arm_assignment ===
class T {
	void m(int k) {
		switch (k) {
			case 1 -> accumulated = transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
			default -> accumulated = 0;
		}
	}
}
// === end ===

// === case: rewrap_args_switch_arm_call ===
class T {
	void m(int k) {
		switch (k) {
			case 1 -> accumulator.consumeEverything(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
			default -> accumulated = 0;
		}
	}
}
// === end ===

// === case: rewrap_args_tab_at_budget ===
class T {
	void m() {
		accumulator.consumeEverything(first, 3000000000l +	bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_tab_one_over ===
class T {
	void m() {
		accumulator.consumeEverything(first, 3000000000l +	bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_text_block_last_refused ===
class T {
	void m() {
		accumulator.consumeEverything(transform(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), """
				text
				""");
	}
}
// === end ===

// === case: rewrap_args_this_lambda ===
class T {
	void m() {
		accumulator.register(this, () -> 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_comment_annotation_array_element ===
class T {
	@Max({
			1,
			// existing
			3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, // why
			2
	})
	long value;
}
// === end ===

// === case: rewrap_comment_annotation_line_follows_statement_rule ===
class T {
	// existing
	@Max(3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) // why
	long value;
}
// === end ===

// === case: rewrap_comment_annotation_member_value_pair_line ===
class T {
	@Max(
			value = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, // why
			other = 2
	)
	long value;
}
// === end ===

// === case: rewrap_comment_annotation_single_value_line ===
class T {
	@Max(
			3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb // why
	)
	long value;
}
// === end ===

// === case: rewrap_comment_argument_label_after_comma_stays ===
class T {
	void m() {
		use(first, /* n= */ 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); // note
	}
}
// === end ===

// === case: rewrap_comment_case_group_fall_through_stays ===
class T {
	void m(int k) {
		switch (k) {
			case 1:
				accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // fallthrough
			case 2:
				accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // Fall through
			default:
				use(accumulated);
		}
	}
}
// === end ===

// === case: rewrap_comment_catch_lines ===
class T {
	void m() {
		try {
			use(1);
		}
		catch (@Max(3000000000l) IllegalStateException e) { // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
			use(2);
		}
		catch (@Max(3000000000l) RuntimeException e) { // yyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyy
			use(3);
		}
	}
}
// === end ===

// === case: rewrap_comment_clause_semicolon_stays ===
class T {
	void m(long total) {
		if (total > 3000000000l); // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		if (total > 1)
			use(1);
		else if (total > 3000000000l); // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		for (; next() < 3000000000l; ); // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		while (next() < 3000000000l); // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		use(total);
	}
}
// === end ===

// === case: rewrap_comment_else_if_braceless ===
class T {
	void m(long total) {
		if (total > 1)
			use(1);
		else if (total > 3000000000l) // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
			use(2);
		else
			use(3);
	}
}
// === end ===

// === case: rewrap_comment_else_if_branches ===
class T {
	void m(long total) {
		if (total > 3000000000l) { // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
			use(1);
			use(2);
		}
		else if (total > 3000000001l) { // yyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyy
			use(3);
			use(4);
		}
		else if (total > 3000000002l) { // zzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzz
			use(5);
			use(6);
		}
	}
}
// === end ===

// === case: rewrap_comment_else_if_condition_continuation ===
class T {
	void m(long total) {
		if (total > 9)
			use(1);
		else if (total > 1
				&& total < 3000000000l) { // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
			use(2);
			use(3);
		}
	}
}
// === end ===

// === case: rewrap_comment_else_if_existing_comment ===
class T {
	void m(long total) {
		if (total > 9)
			use(1);
		// existing
		else if (total > 3000000000l) // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
			use(2);
	}
}
// === end ===

// === case: rewrap_comment_leading_doc_comment_moves ===
class T {
	/** Total. */ long total = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
}
// === end ===

// === case: rewrap_comment_range_markers_stay ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // @formatter:off
	long baaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // spotless:off
	long caaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // endregion
	long daaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // <editor-fold desc="x">
	long eaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // CHECKSTYLE:OFF
}
// === end ===

// === case: rewrap_comment_text_block_end_leads_statement_line ===
class T {
	String text = """
			body
			""" + 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // note
}
// === end ===

// === case: rewrap_comment_trailing_doc_comment_stays ===
// imports: java.util.Map
class T {
	private final Map<String, Integer> counts = buildCounts(3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); /** Cached total. */
	private int total;
}
// === end ===

// === case: rewrap_comment_two_lines_of_one_statement ===
class T {
	void m() {
		accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb // a
				+ 3000000000l + cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc; // b
	}
}
// === end ===

// === case: rewrap_declarators_annotation_line_left ===
class T {
	@Max(3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
	long first = 1, second = 2;
}
// === end ===

// === case: rewrap_declarators_comma_on_next_line_left ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l
			, b = 1;
}
// === end ===

// === case: rewrap_declarators_next_name_on_next_line_left ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l,
			b = 1;
}
// === end ===

// === case: rewrap_params_abstract ===
abstract class T {
	abstract void m(@Max(3000000000l) long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
}
// === end ===

// === case: rewrap_params_ctor ===
class T {
	T(@Max(3000000000l) long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) {
		use(aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa);
		use(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_params_method ===
class T {
	void m(@Max(3000000000l) long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) {
		use(aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa);
		use(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_params_receiver ===
class T {
	void m(T this, @Max(3000000000l) long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) {
		use(aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa);
		use(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_params_record_components ===
record R(@Max(3000000000l) long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) {}
// === end ===

// === case: rewrap_params_record_components_per_line_when_they_fit ===
record R(@Max(3000000000l) long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) {}
// === end ===

// === case: rewrap_params_varargs_generics ===
// imports: java.util.Map
class T {
	void m(@Max(3000000000l) Map<String, Integer> aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, long... bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb) {
		use(aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa);
		use(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_two_identical_touched_long_lines ===
class T {
	void m() {
		accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===