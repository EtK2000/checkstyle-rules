package com.etk2000.checkstyle.inputs.pipeline;

// === case: prefer_import_add_import_before_javadoc_class ===
// package: com.example.app

/** Doc. */
class T {
	java.util.List<String> names;
}
// === end ===

// === case: prefer_import_add_import_below_license_header ===
/* Licensed under the MIT License. */
// package: com.example.app

class T {
	java.util.List<String> names;
}
// === end ===

// === case: prefer_import_add_import_below_static_only ===
// imports: static java.lang.Math.max

class T {
	int top = max(1, 2);
	java.util.List<String> names;
}
// === end ===

// === case: prefer_import_add_import_beside_collection_interface_same_simple_name ===
// imports: java.util.ArrayList

class T {
	java.awt.List awt;

	private void take(ArrayList<String> names) {
		System.out.println(names);
	}
}
// === end ===

// === case: prefer_import_add_import_beside_specific_api_same_simple_name ===

class T {
	java.awt.List awt;

	Object m() {
		final var empty = java.util.Collections.emptyList();
		return empty;
	}
}
// === end ===

// === case: prefer_import_add_import_default_package_no_imports ===
class T {
	java.util.List<String> names;
}
// === end ===

// === case: prefer_import_add_import_expression_site ===

class T {
	Object now = java.time.Instant.now();
}
// === end ===

// === case: prefer_import_add_import_held_back_reverse_order ===

class T {
	Object m() {
		final var empty = java.util.Collections.emptyList();
		return empty;
	}

	void n(java.awt.List awt) {
		awt.removeAll();
	}
}
// === end ===

// === case: prefer_import_add_import_inside_field_sorting_move ===

class T {
	java.util.List<String> zeta;
	java.util.List<String> alpha;
}
// === end ===

// === case: prefer_import_add_import_into_new_group ===
// imports: java.util.Map

class T {
	Map<String, String> map;
	com.foo.Widget widget;
}
// === end ===

// === case: prefer_import_add_import_into_same_group ===
// imports: java.util.Map

class T {
	java.util.List<String> names;
	Map<String, String> map;
}
// === end ===

// === case: prefer_import_add_import_nested_sorts_before_outer ===
// imports: java.util.Map

class T {
	java.util.Map.Entry<String, String> entry;
	Map<String, String> map;
}
// === end ===

// === case: prefer_import_add_import_on_demand_homonym_stays_qualified ===
// imports: java.util.*

class T {
	java.util.List<String> a;
	java.awt.List b;
}
// === end ===

// === case: prefer_import_add_import_package_no_imports ===
// package: com.example.app

class T {
	java.util.List<String> names;
}
// === end ===

// === case: prefer_import_add_import_same_fqn_three_sites ===

class T {
	java.util.List<String> first;

	java.util.List<String> m(java.util.List<String> items) {
		return items;
	}
}
// === end ===

// === case: prefer_import_add_import_split_name_tab_indented ===
class T {
	java.util.
			List<String> names;
}
// === end ===

// === case: prefer_import_add_import_two_fqns_two_imports ===
class T {
	java.util.List<String> names;
	java.util.Set<String> tags;
}
// === end ===

// === case: prefer_import_add_import_wildcard_bare_beside_collection_interface ===
// imports: java.util.*

class T {
	java.awt.List awt;

	private void take(ArrayList<String> names) {
		System.out.println(names);
	}
}
// === end ===

// === case: prefer_import_add_import_wildcard_strip_beside_collection_interface ===
// imports: java.awt.*
// imports: java.util.ArrayList

class T {
	java.awt.List awt;

	private void take(ArrayList<String> names) {
		System.out.println(names);
	}
}
// === end ===

// === case: prefer_import_add_import_wildcard_strip_beside_specific_api ===
// imports: java.awt.*

class T {
	java.awt.List awt;

	Object m() {
		final var empty = java.util.Collections.emptyList();
		return empty;
	}
}
// === end ===