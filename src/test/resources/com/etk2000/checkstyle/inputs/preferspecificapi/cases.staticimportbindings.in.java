package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: type_shadowing_get_last_not_reported_single_static_import_of_a_classpath_member_type_named_items ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Items
class InputSpecificApiTypeShadowingGetLastNotReportedSingleStaticImportOfAClasspathMemberTypeNamedItemsSliceViolation {
	Object last() {
		return Items.get(Items.size() - 1);
	}
}
// === end ===

// === case: type_shadowing_get_zero_not_reported_single_static_import_of_a_classpath_field_named_list ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.List
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroNotReportedSingleStaticImportOfAClasspathFieldNamedListSliceViolation {
	Object first() {
		return List.get(0);
	}
}
// === end ===

// === case: type_shadowing_get_zero_not_reported_single_static_import_of_a_classpath_member_type_named_items ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Items
class InputSpecificApiTypeShadowingGetZeroNotReportedSingleStaticImportOfAClasspathMemberTypeNamedItemsSliceViolation {
	Object first() {
		return Items.get(0);
	}
}
// === end ===

// === case: type_shadowing_get_zero_not_reported_static_on_demand_import_of_a_classpath_class_with_a_field_named_list ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.*
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroNotReportedStaticOnDemandImportOfAClasspathClassWithAFieldNamedListSliceViolation {
	Object first() {
		return List.get(0);
	}
}
// === end ===

// === case: type_shadowing_get_zero_on_a_parameter_beside_a_static_import_of_a_field_named_list ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.List
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroOnAParameterBesideAStaticImportOfAFieldNamedListSliceViolation {
	Object first(List<String> items) {
		return items.get(0); // violation [minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===