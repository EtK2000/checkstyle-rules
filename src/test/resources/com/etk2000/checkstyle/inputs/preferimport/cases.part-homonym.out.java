package com.etk2000.checkstyle.inputs.preferimport;

// === case: homonym_ignored_class_literal_does_not_count ===
// imports: com.etk2000.jia.Import
// imports: java.util.List
@Import(type = java.awt.List.class, as = "AwtList")
class InputPreferImportHomonymIgnoredClassLiteralDoesNotCountSliceViolation {
	List<String> names;
}
// === end ===

// === case: homonym_import_line_does_not_count ===
// imports: com.foo.Collections
// imports: static java.util.Collections.emptyList
class InputPreferImportHomonymImportLineDoesNotCountSliceViolation {
	Collections collections;
	Object empty = emptyList();
}
// === end ===

// === case: homonym_nested_message_name_does_not_count ===
// imports: java.util.Map
// imports: java.security.KeyStore.Entry
class InputPreferImportHomonymNestedMessageNameDoesNotCountSliceViolation {
	Entry keyEntry;
	Map.Entry<String, String> mapEntry;
}
// === end ===

// === case: homonym_obscured_site_does_not_count ===
// imports: java.net.Proxy
class InputPreferImportHomonymObscuredSiteDoesNotCountSliceViolation {
	Proxy proxy;

	boolean check(Class<?> type) {
		try {
			return type.isInterface();
		}
		catch (RuntimeException Proxy) {
			return java.lang.reflect.Proxy.isProxyClass(type);
		}
	}
}
// === end ===

// === case: homonym_own_fqn_import_beside_bound_homonym ===
// imports: java.util.List
class InputPreferImportHomonymOwnFqnImportBesideBoundHomonymSliceViolation {
	java.awt.List awtList;
	List<String> names;
}
// === end ===

// === case: homonym_own_fqn_inherited_member_stays_reported ===
class InputPreferImportHomonymOwnFqnInheritedMemberStaysReportedSliceViolation {
	static class Other extends Missing {
		com.foo.State other;
	}

	static class Worker extends Thread {
		State state;
	}
}
// === end ===

// === case: homonym_own_fqn_java_lang_stays_reported ===
class InputPreferImportHomonymOwnFqnJavaLangStaysReportedSliceViolation {
	static class Other extends Missing {
		com.foo.Thread other;
	}

	Thread thread;
}
// === end ===

// === case: homonym_own_fqn_member_type_stays_reported ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportHomonymOwnFqnMemberTypeStaysReportedSliceViolation {
	static class Leaf {}

	static class Other extends Missing {
		com.foo.Leaf other;
	}

	Leaf leaf;
}
// === end ===

// === case: homonym_own_fqn_on_demand_stays_reported ===
// imports: java.util.*
class InputPreferImportHomonymOwnFqnOnDemandStaysReportedSliceViolation {
	static class Other extends Missing {
		com.foo.Vector other;
	}

	Vector<String> vector;
}
// === end ===

// === case: homonym_own_fqn_same_package_stays_reported ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferImportHomonymOwnFqnSamePackageStaysReportedSliceViolation {
	static class Other extends Missing {
		com.foo.Process other;
	}

	Process process;
}
// === end ===

// === case: homonym_own_fqn_single_import_stays_reported ===
// imports: java.util.List
class InputPreferImportHomonymOwnFqnSingleImportStaysReportedSliceViolation {
	static class Other extends Missing {
		java.awt.List other;
	}

	List<String> names;
}
// === end ===

// === case: homonym_own_fqn_static_on_demand_stays_reported ===
// imports: static java.lang.Thread.*
class InputPreferImportHomonymOwnFqnStaticOnDemandStaysReportedSliceViolation {
	static class Other extends Missing {
		com.foo.State other;
	}

	State state;
	Thread current = currentThread();
}
// === end ===

// === case: homonym_own_fqn_static_single_stays_reported ===
// imports: static java.lang.Thread.State
class InputPreferImportHomonymOwnFqnStaticSingleStaysReportedSliceViolation {
	static class Other extends Missing {
		com.foo.State other;
	}

	State state;

	void start(State initial) {}
}
// === end ===

// === case: homonym_own_fqn_top_level_stays_reported ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportHomonymOwnFqnTopLevelStaysReportedSliceViolation {
	static class Other extends Missing {
		com.foo.Sprocket other;
	}

	Sprocket sprocket;
}

class Sprocket {}
// === end ===

// === case: homonym_owner_and_nested_reported ===
// imports: java.util.Map
// imports: java.util.Map.Entry
class InputPreferImportHomonymOwnerAndNestedReportedSliceViolation {
	Entry<String, String> entry;
	Map<String, String> map;
}
// === end ===

// === case: homonym_same_fqn_repeat_not_a_homonym ===
// imports: java.util.Vector
class InputPreferImportHomonymSameFqnRepeatNotAHomonymSliceViolation {
	Object type = Vector.class;
	Vector<String> first;

	void use(Vector<String> second) {
		first = second;
	}
}
// === end ===

// === case: homonym_scoped_silent_site_does_not_count ===
// imports: com.foo.State
// imports: java.util.concurrent.Future
class InputPreferImportHomonymScopedSilentSiteDoesNotCountSliceViolation {
	abstract static class Task implements Future<String> {
		java.lang.Thread.State state;
	}

	State other;
}
// === end ===

// === case: homonym_simple_names_differ_by_case_reported ===
// imports: com.a.Token
// imports: com.b.token
class InputPreferImportHomonymSimpleNamesDifferByCaseReportedSliceViolation {
	void use(Token upper, token lower) {}
}
// === end ===

// === case: homonym_text_and_javadoc_mentions_do_not_count ===
// imports: com.a.Gear
class InputPreferImportHomonymTextAndJavadocMentionsDoNotCountSliceViolation {
	/** Not a {@link com.b.Gear}. */
	Gear gear;
	String name = "com.b.Gear";
}
// === end ===