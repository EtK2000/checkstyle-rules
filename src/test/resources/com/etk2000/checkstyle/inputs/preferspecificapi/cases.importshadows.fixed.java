// === case: type_shadowing_arrays_as_list_type_on_demand_import_of_an_unreadable_package_beside_java_util_on_demand ===
// imports: com.nonexistent.*
// imports: java.util.*
class InputSpecificApiTypeShadowingArraysAsListTypeOnDemandImportOfAnUnreadablePackageBesideJavaUtilOnDemandSliceViolation {
	List<String> names() {
		return List.of("a", "b");
	}
}
// === end ===