package com.etk2000.checkstyle.inputs.pipeline;

// === case: all_fixable_single_violation ===
class T {
	int x;
}
// === end ===

// === case: all_fixed_no_skip_reasons ===
class T {
	long x = 3000000000L;
	Long y = 4000000000L;
}
// === end ===

// === case: all_imports_removed_keeps_package_blank ===
// package: p

class T {
}
// === end ===

// === case: array_type_style_multi_var_final_local_cascade ===
class T {
	void m() {
		final int[] alpha = {1}, beta = {2};
		alpha[0] = beta[0];
	}
}
// === end ===

// === case: blank_line_after_class_brace_combined_with_before_close ===
class T {
	int x;
}
// === end ===

// === case: blank_line_before_closing_brace_double ===
class T {
	int x;
}
// === end ===

// === case: blank_line_before_closing_brace_triple ===
class T {
	int x;
}
// === end ===

// === case: control_flow_brace_on_own_line_for_each_add_all ===
// imports: java.util.HashSet
// imports: java.util.List
class T {
	void f(HashSet<String> target, List<String> source) {
		target.addAll(source);
	}
}
// === end ===

// === case: control_flow_comment_below_body_past_limit ===
class T {
	void m(boolean flag) {
		if (flag)
			use(1);
			/* wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww */
	}
}
// === end ===

// === case: control_flow_comment_joins_header_past_limit ===
class T {
	void m(int total) {
		/* note */
		if (total > 9 && check(bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb))
			use(1);
	}
}
// === end ===

// === case: control_flow_one_liner_comment_open_past_limit ===
class T {
	void m(boolean flag, int total) {
		if (flag) {
			total = total
					+ bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb; /* a
					b */
		}
	}
}
// === end ===

// === case: do_execute_dry_run_does_not_modify_file ===
class T {
	int[] a = {1, 2};
}
// === end ===

// === case: do_execute_dry_run_fixable_count_matches_violations ===
class T {
	int x;
	@Deprecated
	String b;
	@SuppressWarnings("unused")
	String c;
}
// === end ===

// === case: do_execute_dry_run_returns_correct_count ===
class T {
	int a, b;
	int[] c = {1, 2};
}
// === end ===

// === case: do_execute_suppressed_upper_ell ===
class T {
	long x = 3000000000L;
}
// === end ===

// === case: e2e_dry_vs_normal_run_fixable_count ===
class T {
	int x;
	int[] a = {1};
	long y = 3000000000L;
}
// === end ===

// === case: explicit_initialization_stale_event_inside_field_consolidation_span ===
class T {
	int alpha, zeta;
}
// === end ===

// === case: explicit_initialization_stale_event_inside_field_sorting_span ===
class T {
	private final int alpha = 0;

	private int zeta;
}
// === end ===

// === case: field_consolidation_and_annotation_reorder_with_comment_between ===
class T {
	@Deprecated
	int alpha, beta;
	// trailing comment

	@A
	@B
	void f() {}
}
// === end ===

// === case: field_consolidation_explicit_init_boxed_boolean ===
class T {
	// lazily
	private Boolean cached = false, dirty;
}
// === end ===

// === case: field_consolidation_explicit_init_boxed_wrapped ===
class T {
	private Integer connectionRetryCountForTheSessionManagerOfThisClient = 0;
	private Integer connectionTimeoutMillisecondsForTheSessionManagerOfThisClient;
}
// === end ===

// === case: field_consolidation_explicit_init_session ===
class T {
	private int retries;
	// login name
	private String token, user;
}
// === end ===

// === case: field_consolidation_explicit_init_shortens_long_initializer ===
class T {
	private Integer connectionRetryDelayMillisecondsForTheSessionManagerOfThisClient,
			connectionTimeoutMillisecondsForTheSessionManagerOfThisClient, retries = 0;
}
// === end ===

// === case: field_consolidation_explicit_init_shrunk_line_three_fields ===
class T {
	private final boolean debug = false;

	private int retries, volume = 5;
}
// === end ===

// === case: field_consolidation_explicit_init_stale_same_line_wrapped ===
class T {
	private final boolean debug = false;

	private int retryCountBeforeGivingUpOnTheRemotePlaybackServer;
	private int volumeLevelAppliedToEveryNewlyCreatedPlaybackSession = 5;
}
// === end ===

// === case: field_consolidation_explicit_init_wrapped_value ===
class T {
	private int retries, total;
}
// === end ===

// === case: field_consolidation_interleaved_three_keys_fold ===
class T {
	int a, c;
	static int s, t;
	private int b, d;
}
// === end ===

// === case: field_consolidation_names_out_of_order ===
class T {
	int alpha, zeta;
}
// === end ===

// === case: field_consolidation_prefer_import_shortens_long_initializer ===
// imports: java.util.ArrayList
class T {
	private Object ab = new ArrayList<String>(), cd;
}
// === end ===

// === case: field_consolidation_suppressed_field_sorting_source_order ===
@SuppressWarnings("FieldSorting")
class T {
	private String zeta, alpha;
	private int count;
}
// === end ===

// === case: field_consolidation_suppressed_outer_nested_sorted ===
@SuppressWarnings("FieldSorting")
class T {
	class Inner {
		private int count;
		private String alpha, zeta;
	}

	private int outer;
}
// === end ===

// === case: field_consolidation_tool_directive_skipped ===
class T {
	int alpha;
	int beta; // NOSONAR
}
// === end ===

// === case: field_consolidation_wrapping_four_long_fields ===
class T {
	boolean aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb,
			ccccccccccccccccccccccccccccccccccc, ddddddddddddddddddddddddddddddddddd;
}
// === end ===

// === case: field_sorting_long_initializer_reorders_without_merge ===
class T {
	private int alpha, mid;
	private int zeta = 1_000_000 + 2_000_000 + 3_000_000;
}
// === end ===

// === case: field_sorting_move_exposes_field_consolidation_pair ===
class T {
	// separator
	int alpha, beta, gamma;
}
// === end ===

// === case: field_sorting_split_final_rejoins_field_consolidation ===
class T {
	final int beta = 1;

	final int alpha, gamma;

	T() {
		alpha = 2;
		gamma = 3;
	}
}
// === end ===

// === case: fix_order_bottom_to_top ===
class T {
	int[] a = {1}, b = {2}, c = {3};
}
// === end ===

// === case: fix_until_settled_one_pass_merge_stale_line ===
class T {
	private final boolean debug = false;

	// reset on connect
	private int retries, volume = 5;
}
// === end ===

// === case: fix_until_settled_one_pass_merge_suppressed_line ===
class T {
	private int count = 5, total = 0;
}
// === end ===

// === case: java_lang_import_opening_the_file_takes_its_blank ===
class T {
}
// === end ===

// === case: last_import_keeps_blank_before_class ===
// package: p

// imports: java.util.List

class T {
	List<String> names;
}
// === end ===

// === case: line_count_after_text_block_refused ===
class T {
	int alpha = 1;
	int beta = 2;
	String text = """
			a
			"""; // CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
}
// === end ===

// === case: line_count_block_comment_after_text_block_refused ===
class T {
	int alpha = 1;
	int beta = 2;
	String text = """
			a
			"""; /* CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES */ // note
}
// === end ===

// === case: line_count_block_comment_spanning_lines_refused ===
class T {
	/* CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES
	 */
	boolean flag;
	int alpha = 1;
	int beta = 2;
}
// === end ===

// === case: line_count_over_run_refused ===
class T {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 3 LINES
	int alpha = 1;
	int beta = 2;
	int gamma = 3;
}
// === end ===

// === case: line_count_signed_over_run_refused ===
class T {
	int alpha = 1;
	int beta = 2;
	long other; // CHECKSTYLE IGNORE MagicNumber FOR -1 LINES
}
// === end ===

// === case: line_count_text_in_literals_fixed ===
class T {
	int alpha = 1, beta = 2;
	String label = "// CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES";
	String text = """
			/* CHECKSTYLE IGNORE MagicNumber FOR NEXT 1 LINES */
			""";
}
// === end ===

// === case: line_count_zero_above_run_refused ===
class T {
	// CHECKSTYLE IGNORE MagicNumber FOR NEXT 0 LINES
	boolean flag;
	int alpha = 1;
	int beta = 2;
}
// === end ===

// === case: mixed_fix_and_skip_from_same_check ===
class T {
	enum E {
		A,
		B,
		C
	}

	int a, b;
}
// === end ===

// === case: mixed_one_fixable_one_skipped ===
class T {
	int x;

	void f(String s) {
		do s = """
				text
				""";
		while (true);
	}
}
// === end ===

// === case: mixed_two_fixable_one_skipped ===
class T {
	int x;
	String y;

	void f(String s) {
		do s = """
				text
				""";
		while (true);
	}
}
// === end ===

// === case: multiline_header_condition_fixes ===
class T {
	void m(int k) {
		if (check(3000000000L)
				&& check(3000000001L))
			use(k);
	}
}
// === end ===

// === case: multiline_open_close_third_party_same_line ===
class T {
	void m() {
		foo(3000000000L, 2L);
	}
}
// === end ===

// === case: multiline_stacked_closers_aligned_with_opening_line ===
class T {
	void addDialog() {
		stage.addActor(new XDialog(
				"aaa",
				"bbb"
		).fadeIn());
	}

	Object descendants(Group root) {
		return root.getChildren().stream()
				.flatMap(child -> Stream.concat(
						Stream.of(child),
						child instanceof Group group ? getAllDescendants(group) : Stream.empty()
				));
	}
}
// === end ===

// === case: multiple_checks_multiline_header_unwrapped ===
class T {
	int x;

	void f(boolean a, boolean b) {
		if (a
				&& b)
			System.out.println(a);
	}
}
// === end ===

// === case: multiple_checks_skip_reasons ===
class T {
	int x;

	void f(boolean a, boolean b) {
		if (a
				&& b) { System.out.println(a);
		}
	}
}
// === end ===

// === case: no_violations ===
class T {
	void m() {}
}
// === end ===

// === case: prefer_import_comment_inside_charset_qualifier ===
// imports: java.nio.charset.StandardCharsets

class T {
	Object m() {
		return /* c */ StandardCharsets.UTF_8;
	}
}
// === end ===

// === case: prefer_import_inside_field_consolidation_span_keeps_import ===
// imports: java.util.Map

class T {
	Map<String, Integer> alpha, zeta;
}
// === end ===

// === case: prefer_import_last_segment_annotation_after_modifier_cascade ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target

class T {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	@Ann
	private Outer field;
}
// === end ===

// === case: prefer_import_last_segment_annotation_field_cascade ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target

class T {
	@Target(ElementType.TYPE_USE)
	@interface Ann {}

	@Ann
	@Deprecated
	Outer field;
}
// === end ===

// === case: prefer_import_last_segment_annotation_local_variable_target_cascade ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target

class T {
	@Target({ElementType.LOCAL_VARIABLE, ElementType.TYPE_USE})
	@interface Ann {}

	void m() {
		@Ann
		final Outer outer = make();
		use(outer);
	}
}
// === end ===

// === case: prefer_import_last_segment_annotation_unreadable_then_field_target_cascade ===
// imports: com.foo.Outer
// imports: java.lang.annotation.ElementType
// imports: java.lang.annotation.Target

class T {
	@Target({ElementType.FIELD, ElementType.TYPE_USE})
	@interface Ann {}

	@Ann
	@Missing
	Outer field;
}
// === end ===

// === case: prefer_import_nested_outer_import_becomes_unused ===
// imports: java.util.Map.Entry

class T {
	Entry<String, String> entry;
}
// === end ===

// === case: prefer_import_split_name_explicit_init_on_last_line ===
// imports: java.util.List

class T {
	List<String> names;
}
// === end ===

// === case: prefer_import_split_name_explicit_init_same_continuation_line ===
// imports: java.util.List

class T {
	List<String> names;
}
// === end ===

// === case: prefer_import_split_name_fold_holds_same_line_event ===
// imports: java.util.List
// imports: java.util.Map
// imports: java.util.Set

class T {
	Map<Set, List> field;
}
// === end ===

// === case: prefer_import_split_name_keeps_binding_import ===
// imports: java.util.List

class T {
	List field;
}
// === end ===

// === case: prefer_specific_api_assert_junit5_beside_unused_junit4_import ===
// imports: static org.junit.jupiter.api.Assertions.assertNull
// imports: static org.junit.jupiter.api.Assertions.assertTrue
class T {
	void run(boolean flag) {
		assertTrue(flag);
		assertNull(new Object());
		assertNull(new Object(), "msg");
	}
}
// === end ===

// === case: prefer_specific_api_redundant_import_plus_usage_rewrite ===
// imports: java.util.List
class T {
	boolean run(List<String> other) {
		return List.of("a").equals(other);
	}
}
// === end ===

// === case: prefer_static_import_constant_alias_alone_in_chunk ===
// imports: static foo.Foo.X

class T {
	private int a, b;

	int f() {
		return X + a + b;
	}
}
// === end ===

// === case: redundant_import_contiguous_suppresses_duplicate ===
// imports: java.util.List
class T {
	List<String> s;
}
// === end ===

// === case: redundant_plus_unused_import_second_suppressed ===
class T {
}
// === end ===

// === case: rewrap_comment_else_brace_pulled_up ===
class T {
	void m(long total) {
		if (total > 9)
			use(1);
		// wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		else {
			use(2);
			use(3);
		}
	}
}
// === end ===

// === case: rewrap_comment_escaped_line_terminator_stays ===
class T {
	int total = 0; // wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww \u000a int next;
}
// === end ===

// === case: rewrap_comment_finally_brace_pulled_up ===
class T {
	void m() {
		try {
			use(1);
		}
		// wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		finally {
			use(2);
		}
	}
}
// === end ===

// === case: rewrap_comment_multi_catch_brace_pulled_up ===
class T {
	void m() {
		try {
			use(1);
		}
		// wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
		catch (IllegalStateException
				| IllegalArgumentException e) {
			use(2);
		}
	}
}
// === end ===

// === case: rewrap_multiline_header_brace_at_limit ===
class T {
	void m(int k) {
		if (flag
				&& check(first, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb)) {
			k = k
					+ 1;
		}
		if (flag
				&& check(
						first, bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb
				)) {
			k = k
					+ 1;
		}
	}
}
// === end ===

// === case: test_control_flow_else_if_split_escaped_delimiter_skipped ===
class T {
	void f(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else if (b)
			System.out.println('Q');
	}
}
// === end ===

// === case: test_explicit_initialization_static_singleton_skipped ===
class T {
	static final T INSTANCE = new T();
	static int count = 0;

	T() {
		++count;
	}
}
// === end ===

// === case: test_field_consolidation_wrapping_pre_existing_multi_line_not_flagged ===
class T {
	private boolean areInvestmentFundsTreatedAsPensionLiquidity,
			arePensionsTreatedAsSeparateLiquidity,
			areUnvestedRsusExcludedFromSum,
			areUnvestedRsusTreatedAsSeparateLiquidity;
}
// === end ===

// === case: test_field_sorting_enum_already_sorted ===
enum T {
	ALPHA,
	BETA
}
// === end ===

// === case: test_no_violations ===
class Clean {
	int x = 100;
	int[] a = {1, 2};
}
// === end ===

// === case: test_prefer_import_unreadable_scope_warning_not_fixed ===
class T extends MissingSupertype {
	int max() {
		return java.lang.Integer.MAX_VALUE;
	}
}
// === end ===

// === case: test_prefer_specific_api_strip_on_same_file_type_not_reported ===
class T {
	static class Text {
		boolean isEmpty() {
			return true;
		}

		Text strip() {
			return this;
		}
	}

	boolean f(Text text) {
		return text.strip().isEmpty();
	}
}
// === end ===

// === case: test_prefer_standard_charsets_for_name_inherited_bare_call_warns ===
// imports: java.nio.charset.Charset

class T {
	static class Base {
		static Charset forName(String name) {
			return Charset.defaultCharset();
		}
	}

	static class Derived extends Base {
		Charset f() {
			return forName("UTF-8");
		}
	}
}
// === end ===

// === case: test_prefer_standard_charsets_for_name_static_star_import_warns ===
// imports: static java.nio.charset.Charset.*
// imports: java.nio.charset.Charset

class T {
	Charset f() {
		return forName("UTF-8");
	}
}
// === end ===

// === case: test_prefer_standard_charsets_for_name_top_level_charset_class_not_reported ===
// package: toplevelcharset

// imports: java.nio.charset.*

class T {
	Object f() {
		return Charset.forName("UTF-8");
	}
}

class Charset {
	static Object forName(String name) {
		return name;
	}
}
// === end ===

// === case: test_prefer_standard_charsets_for_name_wildcard_import_in_package_warns ===
// package: com.example

// imports: java.nio.charset.*

class T {
	Charset f() {
		return Charset.forName("UTF-8");
	}
}
// === end ===

// === case: test_prefer_standard_charsets_standard_charsets_foreign_import_warns ===
// imports: com.example.StandardCharsets

class T {
	byte[] f(String s) throws Exception {
		return s.getBytes("UTF-8");
	}

	Object g() {
		return StandardCharsets.class;
	}
}
// === end ===

// === case: test_prefer_standard_charsets_standard_charsets_top_level_shim_warns ===
// package: toplevelshim

class T {
	byte[] f(String s) throws Exception {
		return s.getBytes("UTF-8");
	}
}

final class StandardCharsets {
}
// === end ===

// === case: test_prefer_standard_charsets_unreadable_static_on_demand_owner_not_fixed ===
// imports: static com.unknown.Missing.*

class T {
	byte[] encode(String s) throws Exception {
		return s.getBytes("UTF-8");
	}
}
// === end ===

// === case: test_prefer_var_warning_not_fixed ===
class T {
	void f(int a, int b) {
		final float x = a + b;
	}
}
// === end ===

// === case: trailing_newline_plus_other_fix ===
class T {
	long x = 3000000000L;
}
// === end ===

// === case: unused_import_held_back_by_deferral_deleted_next_pass ===
// imports: java.util.Map
class T {
	int alpha, zeta;
	Map<String, Integer> counts;
}
// === end ===

// === case: verify_clean_handles_multi_pass_stabilization ===
// imports: java.util.List
class T {
	boolean run() {
		return List.of().isEmpty();
	}
}
// === end ===