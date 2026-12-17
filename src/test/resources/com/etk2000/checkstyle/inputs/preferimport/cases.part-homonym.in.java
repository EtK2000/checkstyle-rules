package com.etk2000.checkstyle.inputs.preferimport;

// === case: homonym_ignored_class_literal_does_not_count ===
// imports: com.etk2000.jia.Import
@Import(type = java.awt.List.class, as = "AwtList")
class InputPreferImportHomonymIgnoredClassLiteralDoesNotCountSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: homonym_import_line_does_not_count ===
// imports: static java.util.Collections.emptyList
class InputPreferImportHomonymImportLineDoesNotCountSliceViolation {
	com.foo.Collections collections; // violation: Use an import instead of fully qualified name 'com.foo.Collections'.
	Object empty = emptyList();
}
// === end ===

// === case: homonym_nested_message_name_does_not_count ===
// imports: java.util.Map
class InputPreferImportHomonymNestedMessageNameDoesNotCountSliceViolation {
	java.security.KeyStore.Entry keyEntry; // violation: Use an import instead of fully qualified name 'java.security.KeyStore.Entry'.
	Map.Entry<String, String> mapEntry; // violation (warning): Consider importing the nested type 'Entry' instead of qualifying it through 'Map'.
}
// === end ===

// === case: homonym_obscured_site_does_not_count ===
class InputPreferImportHomonymObscuredSiteDoesNotCountSliceViolation {
	java.net.Proxy proxy; // violation: Use an import instead of fully qualified name 'java.net.Proxy'.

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
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: homonym_own_fqn_inherited_member_stays_reported ===
class InputPreferImportHomonymOwnFqnInheritedMemberStaysReportedSliceViolation {
	static class Other extends Missing {
		com.foo.State other;
	}

	static class Worker extends Thread {
		java.lang.Thread.State state; // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.
	}
}
// === end ===

// === case: homonym_own_fqn_java_lang_stays_reported ===
class InputPreferImportHomonymOwnFqnJavaLangStaysReportedSliceViolation {
	static class Other extends Missing {
		com.foo.Thread other;
	}

	java.lang.Thread thread; // violation: Use an import instead of fully qualified name 'java.lang.Thread'.
}
// === end ===

// === case: homonym_own_fqn_member_type_stays_reported ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportHomonymOwnFqnMemberTypeStaysReportedSliceViolation {
	static class Leaf {}

	static class Other extends Missing {
		com.foo.Leaf other;
	}

	com.etk2000.checkstyle.inputs.preferimport.InputPreferImportHomonymOwnFqnMemberTypeStaysReportedSliceViolation.Leaf leaf; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.inputs.preferimport.InputPreferImportHomonymOwnFqnMemberTypeStaysReportedSliceViolation.Leaf'.
}
// === end ===

// === case: homonym_own_fqn_on_demand_stays_reported ===
// imports: java.util.*
class InputPreferImportHomonymOwnFqnOnDemandStaysReportedSliceViolation {
	static class Other extends Missing {
		com.foo.Vector other;
	}

	java.util.Vector<String> vector; // violation: Use an import instead of fully qualified name 'java.util.Vector'.
}
// === end ===

// === case: homonym_own_fqn_same_package_stays_reported ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferImportHomonymOwnFqnSamePackageStaysReportedSliceViolation {
	static class Other extends Missing {
		com.foo.Process other;
	}

	com.etk2000.checkstyle.testhelpers.Process process; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.Process'.
}
// === end ===

// === case: homonym_own_fqn_single_import_stays_reported ===
// imports: java.util.List
class InputPreferImportHomonymOwnFqnSingleImportStaysReportedSliceViolation {
	static class Other extends Missing {
		java.awt.List other;
	}

	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: homonym_own_fqn_static_on_demand_stays_reported ===
// imports: static java.lang.Thread.*
class InputPreferImportHomonymOwnFqnStaticOnDemandStaysReportedSliceViolation {
	static class Other extends Missing {
		com.foo.State other;
	}

	java.lang.Thread.State state; // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.
	Thread current = currentThread();
}
// === end ===

// === case: homonym_own_fqn_static_single_stays_reported ===
// imports: static java.lang.Thread.State
class InputPreferImportHomonymOwnFqnStaticSingleStaysReportedSliceViolation {
	static class Other extends Missing {
		com.foo.State other;
	}

	java.lang.Thread.State state; // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.

	void start(State initial) {}
}
// === end ===

// === case: homonym_own_fqn_top_level_stays_reported ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportHomonymOwnFqnTopLevelStaysReportedSliceViolation {
	static class Other extends Missing {
		com.foo.Sprocket other;
	}

	com.etk2000.checkstyle.inputs.preferimport.Sprocket sprocket; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.inputs.preferimport.Sprocket'.
}

class Sprocket {}
// === end ===

// === case: homonym_owner_and_nested_reported ===
class InputPreferImportHomonymOwnerAndNestedReportedSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
	java.util.Map<String, String> map; // violation: Use an import instead of fully qualified name 'java.util.Map'.
}
// === end ===

// === case: homonym_same_fqn_repeat_not_a_homonym ===
class InputPreferImportHomonymSameFqnRepeatNotAHomonymSliceViolation {
	Object type = java.util.Vector.class; // violation: Use an import instead of fully qualified name 'java.util.Vector'.
	java.util.Vector<String> first; // violation: Use an import instead of fully qualified name 'java.util.Vector'.

	void use(java.util.Vector<String> second) { // violation: Use an import instead of fully qualified name 'java.util.Vector'.
		first = second;
	}
}
// === end ===

// === case: homonym_scoped_silent_site_does_not_count ===
// imports: java.util.concurrent.Future
class InputPreferImportHomonymScopedSilentSiteDoesNotCountSliceViolation {
	abstract static class Task implements Future<String> {
		java.lang.Thread.State state;
	}

	com.foo.State other; // violation: Use an import instead of fully qualified name 'com.foo.State'.
}
// === end ===

// === case: homonym_simple_names_differ_by_case_reported ===
class InputPreferImportHomonymSimpleNamesDifferByCaseReportedSliceViolation {
	void use(com.a.Token upper, com.b.token lower) {} // violation: Use an import instead of fully qualified name 'com.a.Token'. // violation: Use an import instead of fully qualified name 'com.b.token'.
}
// === end ===

// === case: homonym_text_and_javadoc_mentions_do_not_count ===
class InputPreferImportHomonymTextAndJavadocMentionsDoNotCountSliceViolation {
	/** Not a {@link com.b.Gear}. */
	com.a.Gear gear; // violation: Use an import instead of fully qualified name 'com.a.Gear'.
	String name = "com.b.Gear";
}
// === end ===