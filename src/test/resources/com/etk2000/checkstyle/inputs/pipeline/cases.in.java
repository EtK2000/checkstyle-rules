package com.etk2000.checkstyle.inputs.pipeline;

// === case: all_fixable_single_violation ===
class T {
	int x = 0;
}
// === end ===

// === case: all_fixed_no_skip_reasons ===
class T {
	long x = 3000000000l;
	Long y = 4000000000l;
}
// === end ===

// === case: all_imports_removed_keeps_package_blank ===
// package: p

// imports: a.A
// imports: java.lang.String

class T {
}
// === end ===

// === case: do_execute_dry_run_does_not_modify_file ===
class T {
	int[] a = {1, 2,};
}
// === end ===

// === case: do_execute_dry_run_fixable_count_matches_violations ===
class T {
	@SuppressWarnings("unused")
	String c;
	@Deprecated
	String b;
	int x = 0;
}
// === end ===

// === case: do_execute_dry_run_returns_correct_count ===
class T {
	int b, a;
	int[] c = {1, 2,};
}
// === end ===

// === case: do_execute_suppressed_upper_ell ===
class T {
	long x = 3000000000l;
}
// === end ===

// === case: explicit_initialization_stale_event_inside_field_sorting_span ===
class T {
	private int zeta = 0;
	private final int alpha = 0;
}
// === end ===

// === case: field_consolidation_names_out_of_order ===
class T {
	int zeta;
	int alpha;
}
// === end ===

// === case: field_consolidation_tool_directive_skipped ===
class T {
	int alpha;
	int beta; // NOSONAR
}
// === end ===

// === case: fix_until_settled_one_pass_merge_stale_line ===
class T {
	private int volume = 5;
	private final boolean debug = false;
	private int retries = 0; // reset on connect
}
// === end ===

// === case: fix_until_settled_one_pass_merge_suppressed_line ===
class T {
	private int count = 5;
	private int total = 0;
}
// === end ===

// === case: java_lang_import_opening_the_file_takes_its_blank ===
// imports: java.lang.String

class T {
}
// === end ===

// === case: last_import_keeps_blank_before_class ===
// package: p

// imports: java.util.List
// imports: java.lang.String

class T {
	List<String> names;
}
// === end ===

// === case: mixed_one_fixable_one_skipped ===
class T {
	int x = 0;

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
	int x = 0;
	String y = null;

	void f(String s) {
		do s = """
				text
				""";
		while (true);
	}
}
// === end ===

// === case: no_violations ===
class T {
	void m() {}
}
// === end ===

// === case: redundant_plus_unused_import_second_suppressed ===
// imports: java.lang.String
class T {
}
// === end ===

// === case: test_control_flow_else_if_split_escaped_delimiter_skipped ===
class T {
	void f(boolean a, boolean b) {
		if (a)
			System.out.println(a);
		else
			if (b)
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