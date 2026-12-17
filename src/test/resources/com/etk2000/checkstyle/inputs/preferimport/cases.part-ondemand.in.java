package com.etk2000.checkstyle.inputs.preferimport;

// === case: on_demand_foreign_package_lowercase_head_adds_import ===
// imports: foo.*
class InputPreferImportOnDemandForeignPackageLowercaseHeadAddsImportSliceViolation {
	com.unknown.Widget widget; // violation: Use an import instead of fully qualified name 'com.unknown.Widget'.
}
// === end ===

// === case: on_demand_foreign_package_may_hold_dollar_head_warns ===
// imports: foo.*
class InputPreferImportOnDemandForeignPackageMayHoldDollarHeadWarnsSliceViolation {
	$x.unknown.Widget widget; // violation (warning): Consider an import instead of fully qualified name '$x.unknown.Widget'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: on_demand_foreign_package_may_hold_head_warns ===
// imports: foo.*
class InputPreferImportOnDemandForeignPackageMayHoldHeadWarnsSliceViolation {
	Map.Entry<String, Integer> entry; // violation (warning): Consider an import instead of fully qualified name 'Map.Entry'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: on_demand_foreign_package_may_hold_underscore_head_warns ===
// imports: foo.*
class InputPreferImportOnDemandForeignPackageMayHoldUnderscoreHeadWarnsSliceViolation {
	_x.unknown.Widget widget; // violation (warning): Consider an import instead of fully qualified name '_x.unknown.Widget'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: on_demand_foreign_package_unrelated_fqn_adds_import ===
// imports: foo.*
class InputPreferImportOnDemandForeignPackageUnrelatedFqnAddsImportSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: on_demand_java_lang_name_beside_java_prefixed_foreign_package_warns ===
// imports: javax.annotation.*
class InputPreferImportOnDemandJavaLangNameBesideJavaPrefixedForeignPackageWarnsSliceViolation {
	java.lang.Runnable task; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Runnable'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: on_demand_java_lang_name_beside_jdk_class_members_strips ===
// imports: java.util.Map.*
class InputPreferImportOnDemandJavaLangNameBesideJdkClassMembersStripsSliceViolation {
	java.lang.Runnable task; // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.
}
// === end ===

// === case: on_demand_java_lang_name_beside_jdk_packages_strips ===
// imports: java.io.*
// imports: java.util.*
class InputPreferImportOnDemandJavaLangNameBesideJdkPackagesStripsSliceViolation {
	java.lang.Runnable task; // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.
}
// === end ===

// === case: on_demand_own_class_members_beside_jdk_class_bringing_same_type_strips ===
// imports: java.util.HashMap.*
// imports: java.util.Map.*
class InputPreferImportOnDemandOwnClassMembersBesideJdkClassBringingSameTypeStripsSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: on_demand_own_class_members_beside_jdk_class_holding_name_warns ===
// imports: java.lang.Thread.*
// imports: java.util.concurrent.Future.*
class InputPreferImportOnDemandOwnClassMembersBesideJdkClassHoldingNameWarnsSliceViolation {
	java.lang.Thread.State state; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Thread.State'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: on_demand_own_class_members_beside_jdk_class_lacking_name_strips ===
// imports: java.lang.Thread.*
// imports: java.util.Map.*
class InputPreferImportOnDemandOwnClassMembersBesideJdkClassLackingNameStripsSliceViolation {
	java.lang.Thread.State state; // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.
}
// === end ===

// === case: on_demand_own_class_members_nested_name_strips ===
// imports: java.util.Map.*
class InputPreferImportOnDemandOwnClassMembersNestedNameStripsSliceViolation {
	java.util.Map.Entry<String, Integer> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: on_demand_own_package_beside_foreign_package_warns ===
// imports: foo.*
// imports: java.util.*
class InputPreferImportOnDemandOwnPackageBesideForeignPackageWarnsSliceViolation {
	java.util.Map<String, Integer> field; // violation (warning): Consider an import instead of fully qualified name 'java.util.Map'; a class this file cannot read may give the short name another meaning.
	Object type = java.util.Map.class; // violation (warning): Consider an import instead of fully qualified name 'java.util.Map'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: on_demand_own_package_beside_jdk_package_holding_name_warns ===
// imports: java.awt.*
// imports: java.util.*
class InputPreferImportOnDemandOwnPackageBesideJdkPackageHoldingNameWarnsSliceViolation {
	java.util.List<String> names; // violation (warning): Consider an import instead of fully qualified name 'java.util.List'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: on_demand_own_package_beside_jdk_package_lacking_name_strips ===
// imports: java.io.*
// imports: java.util.*
class InputPreferImportOnDemandOwnPackageBesideJdkPackageLackingNameStripsSliceViolation {
	java.util.Map<String, Integer> field; // violation: Use an import instead of fully qualified name 'java.util.Map'.
}
// === end ===

// === case: on_demand_own_package_beside_unreadable_static_on_demand_warns ===
// imports: java.util.*
// imports: static com.unknown.Missing.*
class InputPreferImportOnDemandOwnPackageBesideUnreadableStaticOnDemandWarnsSliceViolation {
	java.util.Map<String, Integer> field; // violation (warning): Consider an import instead of fully qualified name 'java.util.Map'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: on_demand_single_type_import_outranks_strips ===
// imports: foo.*
// imports: java.util.Map
class InputPreferImportOnDemandSingleTypeImportOutranksStripsSliceViolation {
	java.util.Map<String, Integer> field; // violation: Use an import instead of fully qualified name 'java.util.Map'.
}
// === end ===

// === case: on_demand_static_is_not_type_wildcard_strips ===
// imports: static java.lang.Math.*
class InputPreferImportOnDemandStaticIsNotTypeWildcardStripsSliceViolation {
	java.lang.Runnable task; // violation: Use an import instead of fully qualified name 'java.lang.Runnable'.
}
// === end ===