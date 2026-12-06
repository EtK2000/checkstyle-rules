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

// === case: no_violations ===
class T {
	void m() {}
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

// === case: test_prefer_standard_charsets_for_name_wildcard_import_in_package_warns ===
// package: com.example

// imports: java.nio.charset.*

class T {
	Charset f() {
		return Charset.forName("UTF-8");
	}
}
// === end ===