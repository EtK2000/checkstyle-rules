package com.etk2000.checkstyle.inputs.preferimport;

// === case: bare_use_dotted_parameterised_method_ref_beside_variable ===
// imports: java.util.*
class InputPreferImportBareUseDottedParameterisedMethodRefBesideVariableSliceViolation {
	com.foo.Map other;

	Object key(Object Map) {
		return Optional.of(System.getenv().entrySet().iterator().next()).map(Map.Entry<String, String>::getKey);
	}
}
// === end ===

// === case: bare_use_foreign_on_demand_warns ===
// imports: foo.*
class InputPreferImportBareUseForeignOnDemandWarnsSliceViolation {
	Widget bare;
	com.unknown.Widget widget;
}
// === end ===

// === case: bare_use_head_unreadable_static_owner_warns ===
// imports: java.awt.*
// imports: static com.unknown.Missing.*
class InputPreferImportBareUseHeadUnreadableStaticOwnerWarnsSliceViolation {
	float align = List.TOP_ALIGNMENT;
	java.util.List<String> names;
}
// === end ===

// === case: bare_use_invisible_binder_warns ===
class InputPreferImportBareUseInvisibleBinderWarnsSliceViolation {
	boolean debug = BuildConfig.DEBUG;
	com.foo.BuildConfig config;
}
// === end ===

// === case: bare_use_permits_invisible_binder_warns ===
class InputPreferImportBareUsePermitsInvisibleBinderWarnsSliceViolation {
	sealed interface Shape permits Circle {}

	com.foo.Circle circle;
}
// === end ===

// === case: bare_use_unreadable_supertype_warns ===
class InputPreferImportBareUseUnreadableSupertypeWarnsSliceViolation {
	abstract static class Sub extends MissingSupertype {
		Widget inherited;
	}

	com.foo.Widget widget;
}
// === end ===