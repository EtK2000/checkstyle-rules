package com.etk2000.checkstyle.inputs.pipeline;

// === case: rewrap_annotation_only_left ===
class T {
	Object aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = null;
}
// === end ===

// === case: rewrap_assign_array_initializer_rhs ===
class T {
	long[] values = {3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb};
}
// === end ===

// === case: rewrap_assign_braceless_body ===
class T {
	void m() {
		if (flag)
			accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_assign_braceless_do ===
class T {
	void m() {
		do
			accumulated += 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		while (flag);
	}
}
// === end ===

// === case: rewrap_assign_braceless_do_tier2_body_on_do_line ===
class T {
	void m() {
		do accumulatedaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa += 3000000000l;
		while (flag);
	}
}
// === end ===

// === case: rewrap_assign_braceless_else ===
class T {
	void m() {
		if (flag)
			use(1);
		else
			accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_assign_braceless_for ===
class T {
	void m() {
		for (var i = 0; i < count; ++i)
			accumulated += 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_assign_braceless_for_each ===
class T {
	void m() {
		for (var value : values)
			accumulated += 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_assign_braceless_while ===
class T {
	void m() {
		while (flag)
			accumulated += 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_assign_chained ===
class T {
	void m() {
		firstTarget = accumulated = (3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_assign_cjk ===
class T {
	String aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = "中" + 3000000000l;
}
// === end ===

// === case: rewrap_assign_comparison_not_break ===
class T {
	boolean bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb = (x == 3000000000l || y <= z);
}
// === end ===

// === case: rewrap_assign_compound_operators ===
class T {
	void m() {
		accumulated %= 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		accumulated &= 3000000000l + ccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc;
		accumulated *= 3000000000l + ddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd;
		accumulated += 3000000000l + eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee;
		accumulated -= 3000000000l + fffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff;
		accumulated /= 3000000000l + ggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggggg;
		accumulated <<= 3000000000l + hhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhh;
		accumulated >>= 3000000000l + iiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiii;
		accumulated >>>= 3000000000l + jjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjjj;
		accumulated ^= 3000000000l + kkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkk;
		accumulated |= 3000000000l + lllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllllll;
	}
}
// === end ===

// === case: rewrap_assign_field_at_budget ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l;
}
// === end ===

// === case: rewrap_assign_field_one_over ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l;
}
// === end ===

// === case: rewrap_assign_fits_once_annotation_moves ===
class T {
	@Deprecated(since = "9") long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l;
}
// === end ===

// === case: rewrap_assign_for_init_not_break ===
class T {
	void m() {
		for (long index = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; index < count; ++index)
			use(index);
		for (long first = 3000000000l, second = bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; first < second; ++first)
			use(first);
	}
}
// === end ===

// === case: rewrap_assign_increment_not_break ===
class T {
	void m() {
		++values[(int) (3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)];
	}
}
// === end ===

// === case: rewrap_assign_labeled_and_return_not_break ===
class T {
	long m() {
		outer: accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		return accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_assign_lambda_rhs ===
// imports: java.util.function.LongSupplier
class T {
	LongSupplier supplier = () -> 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
}
// === end ===

// === case: rewrap_assign_lhs_eight_columns ===
class T {
	void m() {
		total = (3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_assign_lhs_nine_columns ===
class T {
	void m() {
		totals = (3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_assign_local ===
class T {
	void m() {
		final long total = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		use(total);
	}
}
// === end ===

// === case: rewrap_assign_mid_line_tab_at_budget ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa =	3000000000l;
}
// === end ===

// === case: rewrap_assign_mid_line_tab_over ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa =	3000000000l;
}
// === end ===

// === case: rewrap_assign_new_rhs ===
class T {
	Holder holder = new Holder(3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
}
// === end ===

// === case: rewrap_assign_rhs_continues_unchanged ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l
			+ b;
}
// === end ===

// === case: rewrap_assign_statement_continues_unchanged ===
class T {
	void m() {
		accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				+ total;
	}
}
// === end ===

// === case: rewrap_assign_string_equals_comma_slashes ===
class T {
	String aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = "k = v, w // x" + 3000000000l;
}
// === end ===

// === case: rewrap_assign_supplementary_at_budget ===
class T {
	String aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = "𝄞" + 3000000000l;
}
// === end ===

// === case: rewrap_assign_supplementary_before_operator ===
class T {
	void m() {
		values["𝄞".length()] = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_assign_supplementary_one_over ===
class T {
	String aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = "𝄞" + 3000000000l;
}
// === end ===

// === case: rewrap_assign_switch_rule_arm ===
class T {
	void m(int k) {
		switch (k) {
			case 1 -> accumulated += 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
			default -> accumulated = 0;
		}
	}
}
// === end ===

// === case: rewrap_assign_tab_expansion_only ===
class T {
	class U {
		class V {
			long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l;
		}
	}
}
// === end ===

// === case: rewrap_assign_ternary_rhs ===
class T {
	long value = flag ? 3000000000l : bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
}
// === end ===

// === case: rewrap_assign_yield_not_break ===
class T {
	long m(int k) {
		return switch (k) {
			case 1 -> {
				use(k);
				yield accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
			}
			default -> 0;
		};
	}
}
// === end ===

// === case: rewrap_comment_above_annotation ===
class T {
	@Deprecated
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // note
}
// === end ===

// === case: rewrap_comment_above_javadoc ===
class T {
	/** Doc. */
	@Deprecated
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // note
}
// === end ===

// === case: rewrap_comment_after_close_paren_line ===
class T {
	void m() {
		accumulated = use(
				first,
				second
		) + 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // note
	}
}
// === end ===

// === case: rewrap_comment_ahead_of_statement_first_line ===
class T {
	void m() {
		/* a */ final long total = first
				+ 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // note
		use(total);
	}
}
// === end ===

// === case: rewrap_comment_argument_label_alone_stays ===
class T {
	void m() {
		final var result = use(/* timeout= */ 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
		use(result);
	}
}
// === end ===

// === case: rewrap_comment_argument_label_stays ===
class T {
	void m() {
		final var result = use(/* timeout= */ 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); // note
		use(result);
	}
}
// === end ===

// === case: rewrap_comment_argument_labels_in_nested_calls ===
class T {
	void m() {
		use(other(/* n= */ 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)); // note
		use(/* f= */ x -> x + 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb); // note
		use(new Holder(/* n= */ 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)); // note
	}
}
// === end ===

// === case: rewrap_comment_argument_line ===
class T {
	void m() {
		final var result = use(
				first,
				3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, // note
				last
		);
		use(result);
	}
}
// === end ===

// === case: rewrap_comment_argument_line_led_by_label ===
class T {
	void m() {
		final var result = use(
				first,
				/* a= */ 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, // note
				last
		);
		use(result);
	}
}
// === end ===

// === case: rewrap_comment_array_initializer_element ===
class T {
	long[] values = {
			1,
			3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, // note
			2
	};
}
// === end ===

// === case: rewrap_comment_block_continues_next_line ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; /* starts
		ends */
}
// === end ===

// === case: rewrap_comment_block_moves ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; /* note */
}
// === end ===

// === case: rewrap_comment_braceless_body ===
class T {
	void m() {
		if (flag)
			accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // note
	}
}
// === end ===

// === case: rewrap_comment_case_group_label_line ===
class T {
	void m(int k) {
		switch (k) {
			case 1: accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // note
			case 2:
				use(accumulated);
				break;

			default:
				accumulated = 0;
		}
	}
}
// === end ===

// === case: rewrap_comment_case_group_statement_continuation ===
class T {
	void m(int k) {
		switch (k) {
			case 1:
				accumulated = first
						+ 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // note
			case 2:
				use(accumulated);
				break;

			default:
				accumulated = 0;
		}
	}
}
// === end ===

// === case: rewrap_comment_class_header_line ===
class T extends Base<@Max(3000000000l) Long> implements Comparable<T>, Runnable, AutoCloseable, Cloneable { // note xxxxx
}
// === end ===

// === case: rewrap_comment_climb_stops_at_blank_line ===
class T {
	// section

	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // note
}
// === end ===

// === case: rewrap_comment_climb_stops_at_trailing_comment ===
class T {
	void m() {
		use(1); // first
		accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // note
	}
}
// === end ===

// === case: rewrap_comment_climbs_past_block_comment ===
class T {
	/*
	 * block
	 */
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // note
}
// === end ===

// === case: rewrap_comment_climbs_past_line_comment_over_annotation ===
class T {
	// existing
	@Deprecated
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // note
}
// === end ===

// === case: rewrap_comment_close_delimiter_in_string ===
class T {
	String aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = "*/" + 3000000000l; /* real */
}
// === end ===

// === case: rewrap_comment_directive_lint_markers_stay ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // fall through
	long baaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; //$FALL-THROUGH$
	long caaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // gitleaks:allow
	long daaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // nosemgrep
	long eaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // lgtm[java/x]
	long faaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // NOLINT
}
// === end ===

// === case: rewrap_comment_directive_on_later_line_moves ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // note
	long b; // NOSONAR
}
// === end ===

// === case: rewrap_comment_directive_other_markers_stay ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // NOPMD
	long baaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; //noinspection X
	long caaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; //$NON-NLS-1$
	long daaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // language=SQL
}
// === end ===

// === case: rewrap_comment_directive_stays ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // NOSONAR
}
// === end ===

// === case: rewrap_comment_fits_with_comment ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // note
}
// === end ===

// === case: rewrap_comment_inline_before_unary_minus ===
class T {
	void m() {
		accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb - /* c */-total;
	}
}
// === end ===

// === case: rewrap_comment_inline_block ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = /* c */ 3000000000l;
}
// === end ===

// === case: rewrap_comment_inline_glued_type_name ===
class T {
	String/* c */ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb = "x" + 3000000000l;
}
// === end ===

// === case: rewrap_comment_inline_spacing_beside_brackets ===
class T {
	void m() {
		accumulated = use(/* c */) + 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		accumulated = values[/* c */ 0] + 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		use(accumulated /* c */, 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
		accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb /* c */;
		use(3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb /* c */);
		accumulated = values[index /* c */] + 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_comment_inline_spacing_one_space ===
class T {
	long m() {
		accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb  /* c */  + total;
		return /* c */bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb + 3000000000l;
	}
}
// === end ===

// === case: rewrap_comment_inside_argument_moves ===
class T {
	void m() {
		use(first + /* c */ 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
	}
}
// === end ===

// === case: rewrap_comment_lambda_body_statement_in_argument ===
class T {
	void m() {
		use(() -> {
			final long total = first
					+ 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // note
			use(total);
		});
	}
}
// === end ===

// === case: rewrap_comment_leading_glued_keeps_indent ===
class T {
	/* c */long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb = 3000000000l;
}
// === end ===

// === case: rewrap_comment_line_moves ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // note
}
// === end ===

// === case: rewrap_comment_method_header_line ===
class T {
	void mmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmm(@Max(3000000000l) long value) { // note
		use(value);
	}
}
// === end ===

// === case: rewrap_comment_moved_code_at_budget ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // note
}
// === end ===

// === case: rewrap_comment_moved_comment_still_long ===
class T {
	long a = 3000000000l; // xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
}
// === end ===

// === case: rewrap_comment_moved_then_assign_break ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // note
}
// === end ===

// === case: rewrap_comment_on_continuation_line ===
class T {
	long total = first
			+ 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // note
}
// === end ===

// === case: rewrap_comment_parameter_line ===
class T {
	void m(
			java.util.List<String> bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, // note
			int count
	) {
		use(count);
	}
}
// === end ===

// === case: rewrap_comment_record_component_line ===
class T {
	record R(
			java.util.List<String> bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, // note
			int count
	) {}
}
// === end ===

// === case: rewrap_comment_refused_after_block_comment_close ===
class T {
	/* a
	b */ long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb = 3000000000l; // note
}
// === end ===

// === case: rewrap_comment_refused_argument_after_block_comment_close ===
class T {
	void m() {
		final var result = use(
				first, /* a
				b */ 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, // note
				last
		);
		use(result);
	}
}
// === end ===

// === case: rewrap_comment_region_marker_stays ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // region X
	long baaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; // regional note
}
// === end ===

// === case: rewrap_comment_slashes_in_string ===
class T {
	String aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = "http://x" + 3000000000l; // note
}
// === end ===

// === case: rewrap_comment_supplementary_before_comment ===
class T {
	String aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = "𝄞𝄞" + 3000000000l; // note
}
// === end ===

// === case: rewrap_comment_switch_rule_label_line ===
class T {
	void m(int k) {
		switch (k) {
			case 1 -> accumulated += 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; // note
			default -> accumulated = 0;
		}
	}
}
// === end ===

// === case: rewrap_comment_two_trailing ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l; /* a */ // b
}
// === end ===

// === case: rewrap_declarators_comment_moves_then_wrap ===
class T {
	long aaaaaaaaaaaaaaaaaa = 3000000000l, bbbbbbbbbbbbbbbbbb = 3000000000l, ccccccccccccccccccccccccccccc = 3000000000l; // note
}
// === end ===

// === case: rewrap_declarators_continuation_line_left ===
class T {
	void m() {
		final long first = 1,
				second = (3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb);
		use(first, second);
	}
}
// === end ===

// === case: rewrap_declarators_continue_next_line_left ===
class T {
	void m() {
		final long first = 1, second = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				+ total;
		use(first, second);
	}
}
// === end ===

// === case: rewrap_declarators_field_at_budget ===
class T {
	long aaaaaaaaaaaaaaaaaa = 3000000000l, bbbbbbbbbbbbbbbbbb = 3000000000l, cccccccccccccccccccccccccccc = 3000000000l;
}
// === end ===

// === case: rewrap_declarators_field_four ===
class T {
	long aaaaaaaaaaaaaaa = 3000000000l, bbbbbbbbbbbbbbb = 3000000000l, ccccccccccccccc = 3000000000l, ddddddddddddddd = 3000000000l;
}
// === end ===

// === case: rewrap_declarators_field_one_over ===
class T {
	long aaaaaaaaaaaaaaaaaa = 3000000000l, bbbbbbbbbbbbbbbbbb = 3000000000l, ccccccccccccccccccccccccccccc = 3000000000l;
}
// === end ===

// === case: rewrap_declarators_fit_once_annotation_moves ===
class T {
	@Deprecated(since = "9", forRemoval = true) long aaaaaaaaaaaaaaa = 3000000000l, bbbbbbbbbbbbbbb = 3000000000l, ccccccccccccccc = 3000000000l;
}
// === end ===

// === case: rewrap_declarators_generic_type_commas ===
// imports: java.util.Map
class T {
	Map<String, Long> mmmmmmmmmmmmmmmmmmmmmmmmmmmmm = Map.of(), nnnnnnnnnnnnnnnnnnnnnnnnnnnnn = Map.of("k", 3000000000l);
}
// === end ===

// === case: rewrap_declarators_local ===
class T {
	void m() {
		final long aaaaaaaaaaaaaaaaaa = 3000000000l, bbbbbbbbbbbbbbbbbb = 3000000000l, ccccccccccccccccccc = 3000000000l;
		use(aaaaaaaaaaaaaaaaaa, bbbbbbbbbbbbbbbbbb, ccccccccccccccccccc);
	}
}
// === end ===

// === case: rewrap_declarators_mixed_init_uninit ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb, cccccccccccccccccccccccccccccccccccccccc = 3000000000l;
}
// === end ===

// === case: rewrap_declarators_not_shorter_stays ===
class T {
	long a, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb = 3000000000l;
}
// === end ===

// === case: rewrap_declarators_one_shorter_wraps ===
class T {
	long ab, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb = 3000000000l;
}
// === end ===

// === case: rewrap_declarators_string_comma_equals_slashes ===
class T {
	String aaaaaaaaaaaaaaaaaaaaa = "k = v, w // x" + 3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbb = "y, z = // w" + 3000000000l;
}
// === end ===

// === case: rewrap_declarators_supplementary ===
class T {
	String aaaaaaaaaaaaaaaaaaaaa = "𝄞𝄞" + 3000000000l, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb = "𝄞" + 3000000000l;
}
// === end ===

// === case: rewrap_declarators_tab_after_comma ===
class T {
	long aaaaaaaaaaaaaaaaaa = 3000000000l,	bbbbbbbbbbbbbbbbbb = 3000000000l, cccccccccccccccccccccccccccc = 3000000000l;
}
// === end ===

// === case: rewrap_fixed_line_equal_to_untouched_line_left ===
class T {
	void m() {
		accumulated = 3000000000L + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
		accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_line_from_first_of_several_passes ===
class T {
	@Deprecated long zeta = 0;

	void m() {
		accumulated = 3000000000l + bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb;
	}
}
// === end ===

// === case: rewrap_prefer_import_split_name_fold ===
class T {
	Object aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = java.util.
		List.of("bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb");
}
// === end ===

// === case: rewrap_two_touched_long_lines ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000l;
	long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb = 3000000000l;
}
// === end ===

// === case: rewrap_untouched_beside_touched ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000L;
	long bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb = 3000000000l;
}
// === end ===

// === case: rewrap_untouched_long_line_only ===
class T {
	long aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa = 3000000000L;
}
// === end ===