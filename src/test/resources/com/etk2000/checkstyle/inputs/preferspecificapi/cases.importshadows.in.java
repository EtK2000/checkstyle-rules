package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: assert_bare_receiver_single_static_import_of_a_member_type_named_otherwise ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.ArraysHolder.Arrays
// imports: org.junit.Assert
class InputSpecificApiAssertBareReceiverSingleStaticImportOfAMemberTypeNamedOtherwiseSliceViolation {
	Object holder() {
		return new Arrays();
	}

	void m(Object value) {
		Assert.assertEquals(null, value); // violation: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_bare_receiver_static_on_demand_import_of_a_member_type_beside_a_single_type_import ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathAssertMemberType.*
// imports: org.junit.Assert
class InputSpecificApiAssertBareReceiverStaticOnDemandImportOfAMemberTypeBesideASingleTypeImportSliceViolation {
	void m(Object value) {
		Assert.assertEquals(null, value); // violation: Use 'assertNull' instead of 'assertEquals' with a 'null' literal.
	}
}
// === end ===

// === case: assert_not_reported_bare_receiver_single_static_import_of_a_member_type_named_assert ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathAssertMemberType.Assert
// imports: org.junit.*
class InputSpecificApiAssertNotReportedBareReceiverSingleStaticImportOfAMemberTypeNamedAssertSliceViolation {
	void m(Object value) {
		Assert.assertEquals(null, value);
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_single_static_import_of_a_classpath_member_type_named_arrays ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.ArraysHolder.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListNotReportedSingleStaticImportOfAClasspathMemberTypeNamedArraysSliceViolation {
	List<CharSequence> names() {
		return Arrays.asList("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_single_static_import_of_a_field_named_arrays ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathTypeNamedFields.Arrays
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListNotReportedSingleStaticImportOfAFieldNamedArraysSliceViolation {
	List<String> names() {
		return Arrays.asList("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_single_static_import_of_an_unreadable_class ===
// imports: static com.nonexistent.Holder.Arrays
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListNotReportedSingleStaticImportOfAnUnreadableClassSliceViolation {
	List<String> names() {
		return Arrays.asList("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_single_type_import_of_a_classpath_arrays ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.ArraysHolder.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListNotReportedSingleTypeImportOfAClasspathArraysSliceViolation {
	List<CharSequence> names() {
		return Arrays.asList("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_single_type_import_of_an_unloadable_arrays ===
// imports: com.nonexistent.Arrays
class InputSpecificApiTypeShadowingArraysAsListNotReportedSingleTypeImportOfAnUnloadableArraysSliceViolation {
	Object names() {
		return Arrays.asList("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_static_on_demand_import_of_a_classpath_class_with_a_field_named_arrays ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathTypeNamedFields.*
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListNotReportedStaticOnDemandImportOfAClasspathClassWithAFieldNamedArraysSliceViolation {
	List<String> names() {
		return Arrays.asList("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_static_on_demand_import_of_a_classpath_member_type_named_arrays ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.ArraysHolder.*
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListNotReportedStaticOnDemandImportOfAClasspathMemberTypeNamedArraysSliceViolation {
	List<CharSequence> names() {
		return Arrays.asList("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_static_on_demand_import_of_a_same_file_class_with_a_field_named_arrays ===
// package: com.etk2000.checkstyle.inputs.preferspecificapi
// imports: static com.etk2000.checkstyle.inputs.preferspecificapi.InputSpecificApiTypeShadowingArraysAsListNotReportedStaticOnDemandImportOfASameFileClassWithAFieldNamedArraysSliceViolation.Holder.*
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListNotReportedStaticOnDemandImportOfASameFileClassWithAFieldNamedArraysSliceViolation {
	static class Holder {
		static final Lister Arrays = new Lister();
	}

	static class Lister {
		List<String> asList(String... items) {
			return null;
		}
	}

	List<String> names() {
		return Arrays.asList("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_type_on_demand_import_of_a_classpath_class_declaring_arrays ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.ArraysHolder.*
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListNotReportedTypeOnDemandImportOfAClasspathClassDeclaringArraysSliceViolation {
	List<CharSequence> names() {
		return Arrays.asList("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_type_on_demand_import_of_an_unreadable_package ===
// imports: com.nonexistent.*
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListNotReportedTypeOnDemandImportOfAnUnreadablePackageSliceViolation {
	Object names() {
		return Arrays.asList("a", "b");
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_static_on_demand_import_of_a_classpath_member_type_beside_a_single_type_import ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.ArraysHolder.*
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListStaticOnDemandImportOfAClasspathMemberTypeBesideASingleTypeImportSliceViolation {
	List<String> names() {
		return Arrays.asList("a", "b"); // violation [minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_type_on_demand_import_of_a_classpath_class_declaring_arrays_beside_a_single_type_import ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.ArraysHolder.*
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListTypeOnDemandImportOfAClasspathClassDeclaringArraysBesideASingleTypeImportSliceViolation {
	List<String> names() {
		return Arrays.asList("a", "b"); // violation [minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_type_on_demand_import_of_an_unreadable_package_beside_java_util_on_demand ===
// imports: com.nonexistent.*
// imports: java.util.*
class InputSpecificApiTypeShadowingArraysAsListTypeOnDemandImportOfAnUnreadablePackageBesideJavaUtilOnDemandSliceViolation {
	List<String> names() {
		return Arrays.asList("a", "b"); // violation [minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: type_shadowing_collect_to_list_not_reported_single_type_import_of_an_unloadable_collectors ===
// imports: com.nonexistent.Collectors
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectToListNotReportedSingleTypeImportOfAnUnloadableCollectorsSliceViolation {
	Object copy(List<String> names) {
		return names.stream().collect(Collectors.toUnmodifiableList());
	}
}
// === end ===

// === case: type_shadowing_collect_to_list_not_reported_type_on_demand_import_of_an_unreadable_package ===
// imports: com.nonexistent.*
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectToListNotReportedTypeOnDemandImportOfAnUnreadablePackageSliceViolation {
	Object copy(List<String> names) {
		return names.stream().collect(Collectors.toUnmodifiableList());
	}
}
// === end ===

// === case: type_shadowing_collect_to_list_static_on_demand_import_of_an_owner_whose_field_named_collectors_is_private ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathPrivateCollectorsField.*
// imports: java.util.List
// imports: java.util.stream.Collectors
class InputSpecificApiTypeShadowingCollectToListStaticOnDemandImportOfAnOwnerWhoseFieldNamedCollectorsIsPrivateSliceViolation {
	List<String> copy(List<String> names) {
		return names.stream().collect(Collectors.toUnmodifiableList()); // violation: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_not_reported_single_static_import_of_a_classpath_member_type_named_collections ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.CollectionsHolder.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsEmptyListNotReportedSingleStaticImportOfAClasspathMemberTypeNamedCollectionsSliceViolation {
	List<String> names() {
		return Collections.emptyList();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_not_reported_single_static_import_of_a_field_named_collections ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathTypeNamedFields.Collections
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsEmptyListNotReportedSingleStaticImportOfAFieldNamedCollectionsSliceViolation {
	List<String> names() {
		return Collections.emptyList();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_not_reported_single_type_import_of_a_classpath_collections ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.CollectionsHolder.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsEmptyListNotReportedSingleTypeImportOfAClasspathCollectionsSliceViolation {
	List<String> names() {
		return Collections.emptyList();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_not_reported_type_on_demand_import_of_a_classpath_class_declaring_collections ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.CollectionsHolder.*
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsEmptyListNotReportedTypeOnDemandImportOfAClasspathClassDeclaringCollectionsSliceViolation {
	List<String> names() {
		return Collections.emptyList();
	}
}
// === end ===

// === case: type_shadowing_string_format_not_reported_single_static_import_of_a_classpath_member_type_named_string ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.StringHolder.String
class InputSpecificApiTypeShadowingStringFormatNotReportedSingleStaticImportOfAClasspathMemberTypeNamedStringSliceViolation {
	Object text(Object value) {
		return String.format("a %s", value);
	}
}
// === end ===

// === case: type_shadowing_string_format_not_reported_single_static_import_of_a_field_named_string ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathTypeNamedFields.String
class InputSpecificApiTypeShadowingStringFormatNotReportedSingleStaticImportOfAFieldNamedStringSliceViolation {
	Object text(Object value) {
		return String.format("a %s", value);
	}
}
// === end ===

// === case: type_shadowing_string_format_not_reported_single_type_import_of_a_classpath_string ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers.StringHolder.String
class InputSpecificApiTypeShadowingStringFormatNotReportedSingleTypeImportOfAClasspathStringSliceViolation {
	Object text(Object value) {
		return String.format("a %s", value);
	}
}
// === end ===