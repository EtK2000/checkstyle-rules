package com.etk2000.checkstyle.inputs.pipeline;

// === case: rewrap_args_after_text_block_end ===
class T {
	String text = """
			body %s %s
			""".formatted(
			3000000000L,
			bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
	);
}
// === end ===

// === case: rewrap_args_annotation_pairs ===
class T {
	@Max(
			value = 3000000000L,
			other = bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
	)
	long value;
}
// === end ===

// === case: rewrap_args_call_statement ===
class T {
	void m() {
		consumeEverythingAccumulatedSoFarIntoTheTargetBufferAndFlushIt(
				3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_chain_continuation_led_by_dot ===
class T {
	void m() {
		builder
				.withFirst(aaaaaaaaaaaaaaaaaaaa)
				.withSecond(
						3000000000L,
						bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				);
	}
}
// === end ===

// === case: rewrap_args_chain_first_call_second_round ===
class T {
	void m() {
		builder.withFirst(
				aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
				3000000000L
		).withSecond(
				bbbbbbbbbbbbbbbbbbbb, cccccccccccccccccccc
		);
	}
}
// === end ===

// === case: rewrap_args_chain_last_call_only ===
class T {
	void m() {
		builder.withFirst(aaaaaaaaaaaaaaaaaaaa).withSecond(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_chain_type_witness ===
class T {
	void m() {
		builder.withFirst(aaaaaaaaaaaaaaaaaaaa).<Long>withSecond(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_chained_constructor ===
class T {
	void m() {
		accumulator.put("key", new JSONObject()
				.put("first", 3000000000L).put("second", bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
		);
	}
}
// === end ===

// === case: rewrap_args_chained_constructor_call_resplit ===
class T {
	void m() {
		accumulator.put("key", new JSONObject()
				.put(
						"first",
						3000000000L,
						bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				)
		);
	}
}
// === end ===

// === case: rewrap_args_comment_directive_stays ===
class T {
	void m() {
		accumulator.consumeEverything(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); // NOSONAR
	}
}
// === end ===

// === case: rewrap_args_comment_label_blocks ===
class T {
	void m() {
		accumulator.consumeEverything(/* limit= */ 3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_comment_moved_then_split ===
class T {
	void m() {
		// why
		accumulator.consumeEverything(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_compute_if_absent ===
class T {
	void m() {
		accumulator.computeIfAbsent(key, k -> {
			return transform(
					3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
			);
		});
	}
}
// === end ===

// === case: rewrap_args_continuation_one_line_at_budget ===
class T {
	void m() {
		accumulator.consumeEverything(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_continuation_one_over_per_line ===
class T {
	void m() {
		accumulator.consumeEverything(
				3000000000L,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_control_conditions ===
class T {
	void m(int k) {
		if (check(
				3000000000L,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		))
			use(k);
		for (var i = start(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); i < k; ++i)
			use(i);
		switch (select(
				3000000000L,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		)) {
			case 1 -> use(k);
			default -> use(0);
		}
		do use(k);
		while (check(
				3000000000L,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		));
	}
}
// === end ===

// === case: rewrap_args_ctor_call_this ===
class T {
	T() {
		this(
				3000000000L,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}

	T(long first, long second) {
		use(first, second);
	}
}
// === end ===

// === case: rewrap_args_declarators_win ===
class T {
	long first = transform(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb),
			second = transform(cccccccccccccccccc, dd);
}
// === end ===

// === case: rewrap_args_delimiters_in_literals ===
class T {
	void m() {
		accumulator.consumeEverything(
				"a, (b)",
				',',
				')',
				3000000000L,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_enum_constant ===
enum E {
	FIRST(
			3000000000L,
			bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
	),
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
		label.setText(context.getResources().getQuantityString(
				R.plurals.items, 3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		));
	}
}
// === end ===

// === case: rewrap_args_get_string ===
// imports: android.content.Context
class T {
	void m(Context context) {
		label.setText(context.getString(
				R.string.greeting,
				3000000000L,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		));
	}
}
// === end ===

// === case: rewrap_args_get_string_unknown_receiver ===
class T {
	void m() {
		label.setText(
				holder.getString(
						R.string.greeting,
						3000000000L,
						bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				)
		);
	}
}
// === end ===

// === case: rewrap_args_label_refused ===
class T {
	void m() {
		outer: accumulator.consumeEverything(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_map_of ===
// imports: java.util.Map
class T {
	void m() {
		accumulator.consumeEverything(Map.of(
				"first", 3000000000L, "second", bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		));
	}
}
// === end ===

// === case: rewrap_args_nested_inner_resplit ===
class T {
	void m() {
		accumulator.consumeEverything(
				transform(
						3000000000L,
						bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb,
						cc
				),
				dd
		);
	}
}
// === end ===

// === case: rewrap_args_nested_outer_fits ===
class T {
	void m() {
		accumulator.consumeEverything(
				transform(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), cc
		);
	}
}
// === end ===

// === case: rewrap_args_nested_outer_per_line_inner_fits ===
class T {
	void m() {
		accumulator.consumeEverything(
				transform(
						3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				),
				cccccccccccccccccccccccccccccc
		);
	}
}
// === end ===

// === case: rewrap_args_nested_sole_call_outer_first ===
class T {
	void m() {
		accumulator.consumeEverything(
				transform(
						3000000000L,
						bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb,
						cccccccccccccccccccc
				)
		);
	}
}
// === end ===

// === case: rewrap_args_non_sole_lambda ===
class T {
	void m() {
		accumulator.register(
				first,
				() -> 3000000000L
						+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_non_sole_new ===
class T {
	void m() {
		accumulator.consumeEverything(
				first,
				new Holder(
						3000000000L,
						bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				)
		);
	}
}
// === end ===

// === case: rewrap_args_not_shorter_stays ===
class T {
	void m() {
		apply(3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_post_delayed ===
class T {
	void m() {
		handler.postDelayed(() -> {
			accumulate(
					3000000000L,
					bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
			);
		}, 100);
	}
}
// === end ===

// === case: rewrap_args_put_new ===
class T {
	void m() {
		accumulator.put("key", new Holder(
				3000000000L,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		));
	}
}
// === end ===

// === case: rewrap_args_qualified_new ===
class T {
	void m() {
		accumulator.consumeEverything(
				outer.new Inner(
						3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				),
				cc
		);
	}
}
// === end ===

// === case: rewrap_args_r_id_lambda ===
class T {
	void m() {
		accumulator.register(R.id.button, () ->
				3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_rcurly_led_refused ===
class T {
	void m() {
		executor.submit(() -> {
			use(1);
		}).consumeEverything(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_set_of ===
// imports: java.util.Set
class T {
	void m() {
		accumulator.consumeEverything(Set.of(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		));
	}
}
// === end ===

// === case: rewrap_args_shared_argument_line_left ===
class T {
	void m() {
		accumulator.consumeEverything(
				transform(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), cccccccccccccc
		);
	}
}
// === end ===

// === case: rewrap_args_shorter_wraps ===
class T {
	void m() {
		accept(
				3000000000L
						+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_sole_anonymous_class ===
class T {
	void m() {
		accumulator.consumeEverything(new Holder(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		) {
			int count;
		});
	}
}
// === end ===

// === case: rewrap_args_sole_braced_lambda ===
class T {
	void m() {
		accumulator.consumeEverything(() -> {
			accumulate(
					3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
			);
		});
	}
}
// === end ===

// === case: rewrap_args_sole_lambda ===
class T {
	void m() {
		accumulator.consumeEverything(() ->
				3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_sole_lambda_body_resplit ===
class T {
	void m() {
		accumulator.register(this, () ->
				transform(
						3000000000L,
						bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				)
		);
	}
}
// === end ===

// === case: rewrap_args_sole_list_of ===
// imports: java.util.List
class T {
	void m() {
		accumulator.consumeEverything(List.of(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		));
	}
}
// === end ===

// === case: rewrap_args_sole_new ===
class T {
	void m() {
		accumulator.consumeEverything(new Holder(
				3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		));
	}
}
// === end ===

// === case: rewrap_args_super_one_never_shorter ===
class T extends Base {
	T() {
		super(3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_args_super_two ===
class T extends Base {
	T() {
		super(
				3000000000L,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_supplementary_at_budget ===
class T {
	void m() {
		accumulator.consumeEverything(
				"𝄞", 3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_supplementary_one_over ===
class T {
	void m() {
		accumulator.consumeEverything(
				"𝄞",
				3000000000L,
				bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_switch_arm_assignment ===
class T {
	void m(int k) {
		switch (k) {
			case 1 -> accumulated = transform(
					3000000000L,
					bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
			);
			default -> accumulated = 0;
		}
	}
}
// === end ===

// === case: rewrap_args_switch_arm_call ===
class T {
	void m(int k) {
		switch (k) {
			case 1 -> accumulator.consumeEverything(
					3000000000L,
					bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
			);
			default -> accumulated = 0;
		}
	}
}
// === end ===

// === case: rewrap_args_tab_at_budget ===
class T {
	void m() {
		accumulator.consumeEverything(
				first, 3000000000L +	bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_tab_one_over ===
class T {
	void m() {
		accumulator.consumeEverything(
				first,
				3000000000L +	bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_args_text_block_last_refused ===
class T {
	void m() {
		accumulator.consumeEverything(transform(3000000000L, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb), """
				text
				""");
	}
}
// === end ===

// === case: rewrap_args_this_lambda ===
class T {
	void m() {
		accumulator.register(this, () ->
				3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
		);
	}
}
// === end ===

// === case: rewrap_comment_annotation_array_element ===
class T {
	@Max({
			1,
			// existing
			// why
			3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb,
			2
	})
	long value;
}
// === end ===

// === case: rewrap_comment_annotation_line_follows_statement_rule ===
class T {
	// why
	// existing
	@Max(3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
	long value;
}
// === end ===

// === case: rewrap_comment_annotation_member_value_pair_line ===
class T {
	@Max(
			// why
			value = 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb,
			other = 2
	)
	long value;
}
// === end ===

// === case: rewrap_comment_annotation_single_value_line ===
class T {
	@Max(
			// why
			3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
	)
	long value;
}
// === end ===

// === case: rewrap_comment_argument_label_after_comma_stays ===
class T {
	void m() {
		// note
		use(first, /* n= */ 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_comment_case_group_fall_through_stays ===
class T {
	void m(int k) {
		switch (k) {
			case 1:
				accumulated = 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // fallthrough
			case 2:
				accumulated = 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // Fall through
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
		// wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		catch (@Max(3000000000L) IllegalStateException e) {
			use(2);
		}
		// yyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyy
		catch (@Max(3000000000L) RuntimeException e) {
			use(3);
		}
	}
}
// === end ===

// === case: rewrap_comment_clause_semicolon_stays ===
class T {
	void m(long total) {
		if (total > 3000000000L); // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		if (total > 1)
			use(1);
		else if (total > 3000000000L); // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		for (; next() < 3000000000L; ); // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		while (next() < 3000000000L); // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		use(total);
	}
}
// === end ===

// === case: rewrap_comment_else_if_braceless ===
class T {
	void m(long total) {
		if (total > 1)
			use(1);
		// wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		else if (total > 3000000000L)
			use(2);
		else
			use(3);
	}
}
// === end ===

// === case: rewrap_comment_else_if_branches ===
class T {
	void m(long total) {
		// wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		if (total > 3000000000L) {
			use(1);
			use(2);
		}
		// yyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyy
		else if (total > 3000000001L) {
			use(3);
			use(4);
		}
		// zzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzz
		else if (total > 3000000002L) {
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
		// wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		else if (total > 1
				&& total < 3000000000L) {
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
		// wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		// existing
		else if (total > 3000000000L)
			use(2);
	}
}
// === end ===

// === case: rewrap_comment_leading_doc_comment_moves ===
class T {
	/** Total. */
	long total = 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
}
// === end ===

// === case: rewrap_comment_range_markers_stay ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000L; // @formatter:off
	long baaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000L; // spotless:off
	long caaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000L; // endregion
	long daaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000L; // <editor-fold desc="x">
	long eaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000L; // CHECKSTYLE:OFF
}
// === end ===

// === case: rewrap_comment_text_block_end_leads_statement_line ===
class T {
	// note
	String text = """
			body
			""" + 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
}
// === end ===

// === case: rewrap_comment_trailing_doc_comment_stays ===
// imports: java.util.Map
class T {
	private final Map<String, Integer> counts = buildCounts(3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); /** Cached total. */
	private int total;
}
// === end ===

// === case: rewrap_comment_two_lines_of_one_statement ===
class T {
	void m() {
		// a
		// b
		accumulated = 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				+ 3000000000L + cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
	}
}
// === end ===

// === case: rewrap_declarators_annotation_line_left ===
class T {
	@Max(3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)
	long first = 1, second = 2;
}
// === end ===

// === case: rewrap_declarators_comma_on_next_line_left ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000L
			, b = 1;
}
// === end ===

// === case: rewrap_declarators_next_name_on_next_line_left ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000L,
			b = 1;
}
// === end ===

// === case: rewrap_params_abstract ===
abstract class T {
	abstract void m(
			@Max(3000000000L) long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
			long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
	);
}
// === end ===

// === case: rewrap_params_ctor ===
class T {
	T(
			@Max(3000000000L) long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
			long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
	) {
		use(aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa);
		use(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_params_method ===
class T {
	void m(
			@Max(3000000000L) long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
			long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
	) {
		use(aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa);
		use(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_params_receiver ===
class T {
	void m(
			T this,
			@Max(3000000000L) long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
			long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
	) {
		use(aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa);
		use(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_params_record_components ===
record R(
		@Max(3000000000L) long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
		long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
) {}
// === end ===

// === case: rewrap_params_record_components_per_line_when_they_fit ===
record R(
		@Max(3000000000L) long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
		long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
) {}
// === end ===

// === case: rewrap_params_varargs_generics ===
// imports: java.util.Map
class T {
	void m(
			@Max(3000000000L) Map<String, Integer> aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa,
			long... bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
	) {
		use(aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa);
		use(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_two_identical_touched_long_lines ===
class T {
	void m() {
		accumulated = 3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		accumulated = 3000000000L
				+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===