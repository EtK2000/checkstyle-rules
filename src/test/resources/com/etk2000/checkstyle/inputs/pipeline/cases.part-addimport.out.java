package com.etk2000.checkstyle.inputs.pipeline;

// === case: prefer_import_add_import_before_javadoc_class ===
// package: com.example.app

// imports: java.util.List

/** Doc. */
class T {
	List<String> names;
}
// === end ===

// === case: prefer_import_add_import_below_license_header ===
/* Licensed under the MIT License. */
// package: com.example.app

// imports: java.util.List

class T {
	List<String> names;
}
// === end ===

// === case: prefer_import_add_import_below_static_only ===
// imports: static java.lang.Math.max

// imports: java.util.List

class T {
	int top = max(1, 2);
	List<String> names;
}
// === end ===

// === case: prefer_import_add_import_beside_collection_interface_same_simple_name ===
// imports: java.util.List

class T {
	java.awt.List awt;

	private void take(List<String> names) {
		System.out.println(names);
	}
}
// === end ===

// === case: prefer_import_add_import_beside_specific_api_same_simple_name ===
// imports: java.awt.List
// imports: java.util.Collections

class T {
	List awt;

	Object m() {
		final var empty = Collections.emptyList();
		return empty;
	}
}
// === end ===

// === case: prefer_import_add_import_default_package_no_imports ===
// imports: java.util.List

class T {
	List<String> names;
}
// === end ===

// === case: prefer_import_add_import_expression_site ===
// imports: java.time.Instant

class T {
	Object now = Instant.now();
}
// === end ===

// === case: prefer_import_add_import_held_back_reverse_order ===
// imports: java.awt.List
// imports: java.util.Collections

class T {
	Object m() {
		final var empty = Collections.emptyList();
		return empty;
	}

	void n(List awt) {
		awt.removeAll();
	}
}
// === end ===

// === case: prefer_import_add_import_inside_field_sorting_move ===
// imports: java.util.List

class T {
	List<String> alpha, zeta;
}
// === end ===

// === case: prefer_import_add_import_into_new_group ===
// imports: com.foo.Widget

// imports: java.util.Map

class T {
	Map<String, String> map;
	Widget widget;
}
// === end ===

// === case: prefer_import_add_import_into_same_group ===
// imports: java.util.List
// imports: java.util.Map

class T {
	List<String> names;
	Map<String, String> map;
}
// === end ===

// === case: prefer_import_add_import_nested_sorts_before_outer ===
// imports: java.util.Map.Entry
// imports: java.util.Map

class T {
	Entry<String, String> entry;
	Map<String, String> map;
}
// === end ===

// === case: prefer_import_add_import_on_demand_homonym_stays_qualified ===
// imports: java.util.*

class T {
	java.awt.List b;
	List<String> a;
}
// === end ===

// === case: prefer_import_add_import_package_no_imports ===
// package: com.example.app

// imports: java.util.List

class T {
	List<String> names;
}
// === end ===

// === case: prefer_import_add_import_same_fqn_three_sites ===
// imports: java.util.List

class T {
	List<String> first;

	List<String> m(List<String> items) {
		return items;
	}
}
// === end ===

// === case: prefer_import_add_import_split_name_tab_indented ===
// imports: java.util.List

class T {
	List<String> names;
}
// === end ===

// === case: prefer_import_add_import_two_fqns_two_imports ===
// imports: java.util.List
// imports: java.util.Set

class T {
	List<String> names;
	Set<String> tags;
}
// === end ===

// === case: prefer_import_add_import_wildcard_bare_beside_collection_interface ===
// imports: java.util.*

class T {
	java.awt.List awt;

	private void take(List<String> names) {
		System.out.println(names);
	}
}
// === end ===

// === case: prefer_import_add_import_wildcard_strip_beside_collection_interface ===
// imports: java.awt.*
// imports: java.util.ArrayList

class T {
	List awt;

	private void take(ArrayList<String> names) {
		System.out.println(names);
	}
}
// === end ===

// === case: prefer_import_add_import_wildcard_strip_beside_specific_api ===
// imports: java.awt.*
// imports: java.util.Collections

class T {
	List awt;

	Object m() {
		final var empty = Collections.emptyList();
		return empty;
	}
}
// === end ===