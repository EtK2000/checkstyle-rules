package com.etk2000.checkstyle.inputs.preferimport;

// === case: on_demand_foreign_package_lowercase_head_adds_import ===
// imports: com.unknown.Widget
// imports: foo.*
class InputPreferImportOnDemandForeignPackageLowercaseHeadAddsImportSliceViolation {
	Widget widget;
}
// === end ===

// === case: on_demand_foreign_package_may_hold_dollar_head_warns ===
// imports: foo.*
class InputPreferImportOnDemandForeignPackageMayHoldDollarHeadWarnsSliceViolation {
	$x.unknown.Widget widget;
}
// === end ===

// === case: on_demand_foreign_package_may_hold_head_warns ===
// imports: foo.*
class InputPreferImportOnDemandForeignPackageMayHoldHeadWarnsSliceViolation {
	Map.Entry<String, Integer> entry;
}
// === end ===

// === case: on_demand_foreign_package_may_hold_underscore_head_warns ===
// imports: foo.*
class InputPreferImportOnDemandForeignPackageMayHoldUnderscoreHeadWarnsSliceViolation {
	_x.unknown.Widget widget;
}
// === end ===

// === case: on_demand_foreign_package_unrelated_fqn_adds_import ===
// imports: foo.*
// imports: java.util.List
class InputPreferImportOnDemandForeignPackageUnrelatedFqnAddsImportSliceViolation {
	List<String> names;
}
// === end ===

// === case: on_demand_java_lang_name_beside_java_prefixed_foreign_package_warns ===
// imports: javax.annotation.*
class InputPreferImportOnDemandJavaLangNameBesideJavaPrefixedForeignPackageWarnsSliceViolation {
	java.lang.Runnable task;
}
// === end ===

// === case: on_demand_java_lang_name_beside_jdk_class_members_strips ===
// imports: java.util.Map.*
class InputPreferImportOnDemandJavaLangNameBesideJdkClassMembersStripsSliceViolation {
	Runnable task;
}
// === end ===

// === case: on_demand_java_lang_name_beside_jdk_packages_strips ===
// imports: java.io.*
// imports: java.util.*
class InputPreferImportOnDemandJavaLangNameBesideJdkPackagesStripsSliceViolation {
	Runnable task;
}
// === end ===

// === case: on_demand_own_class_members_beside_jdk_class_bringing_same_type_strips ===
// imports: java.util.HashMap.*
// imports: java.util.Map.*
class InputPreferImportOnDemandOwnClassMembersBesideJdkClassBringingSameTypeStripsSliceViolation {
	Entry<String, String> entry;
}
// === end ===

// === case: on_demand_own_class_members_beside_jdk_class_holding_name_warns ===
// imports: java.lang.Thread.*
// imports: java.util.concurrent.Future.*
class InputPreferImportOnDemandOwnClassMembersBesideJdkClassHoldingNameWarnsSliceViolation {
	java.lang.Thread.State state;
}
// === end ===

// === case: on_demand_own_class_members_beside_jdk_class_lacking_name_strips ===
// imports: java.lang.Thread.*
// imports: java.util.Map.*
class InputPreferImportOnDemandOwnClassMembersBesideJdkClassLackingNameStripsSliceViolation {
	State state;
}
// === end ===

// === case: on_demand_own_class_members_nested_name_strips ===
// imports: java.util.Map.*
class InputPreferImportOnDemandOwnClassMembersNestedNameStripsSliceViolation {
	Entry<String, Integer> entry;
}
// === end ===

// === case: on_demand_own_package_beside_foreign_package_warns ===
// imports: foo.*
// imports: java.util.*
class InputPreferImportOnDemandOwnPackageBesideForeignPackageWarnsSliceViolation {
	java.util.Map<String, Integer> field;
	Object type = java.util.Map.class;
}
// === end ===

// === case: on_demand_own_package_beside_jdk_package_holding_name_warns ===
// imports: java.awt.*
// imports: java.util.*
class InputPreferImportOnDemandOwnPackageBesideJdkPackageHoldingNameWarnsSliceViolation {
	java.util.List<String> names;
}
// === end ===

// === case: on_demand_own_package_beside_jdk_package_lacking_name_strips ===
// imports: java.io.*
// imports: java.util.*
class InputPreferImportOnDemandOwnPackageBesideJdkPackageLackingNameStripsSliceViolation {
	Map<String, Integer> field;
}
// === end ===

// === case: on_demand_own_package_beside_unreadable_static_on_demand_warns ===
// imports: java.util.*
// imports: static com.unknown.Missing.*
class InputPreferImportOnDemandOwnPackageBesideUnreadableStaticOnDemandWarnsSliceViolation {
	java.util.Map<String, Integer> field;
}
// === end ===

// === case: on_demand_single_type_import_outranks_strips ===
// imports: foo.*
// imports: java.util.Map
class InputPreferImportOnDemandSingleTypeImportOutranksStripsSliceViolation {
	Map<String, Integer> field;
}
// === end ===

// === case: on_demand_static_is_not_type_wildcard_strips ===
// imports: static java.lang.Math.*
class InputPreferImportOnDemandStaticIsNotTypeWildcardStripsSliceViolation {
	Runnable task;
}
// === end ===