package com.etk2000.checkstyle.inputs.preferspecificapi;

// === case: type_shadowing_arrays_as_list_arrays_declared_in_a_sibling_class ===
// imports: java.util.Arrays
class InputSpecificApiTypeShadowingArraysAsListArraysDeclaredInASiblingClassSliceViolation {
	static class Holder {
		int names() {
			return Arrays.asList("a", "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
		}
	}

	static class Other {
		static class Arrays {
		}
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_beside_a_type_not_named_arrays ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListBesideATypeNotNamedArraysSliceViolation {
	static class Lister {
		static List<String> asList(String... items) {
			return null;
		}
	}

	int names() {
		return Arrays.asList("a", "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_classpath_parameterized_inner_supertype_without_the_field ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
// imports: java.util.Arrays
class InputSpecificApiTypeShadowingArraysAsListClasspathParameterizedInnerSupertypeWithoutTheFieldSliceViolation extends ClasspathGenericOuter<Object>.Inner {
	InputSpecificApiTypeShadowingArraysAsListClasspathParameterizedInnerSupertypeWithoutTheFieldSliceViolation(ClasspathGenericOuter<Object> outer) {
		outer.super();
	}

	int names() {
		return Arrays.asList("a", "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_in_a_class_with_a_readable_supertype_without_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathPlainField
// imports: java.util.Arrays
class InputSpecificApiTypeShadowingArraysAsListInAClassWithAReadableSupertypeWithoutTheMemberSliceViolation extends ClasspathPlainField {
	int names() {
		return Arrays.asList("a", "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.Arrays
class InputSpecificApiTypeShadowingArraysAsListInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	int names() {
		return Arrays.asList("a", "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_classpath_parameterized_inner_supertype_declares_a_field_named_arrays ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericInnerMembers
// imports: java.util.Arrays
class InputSpecificApiTypeShadowingArraysAsListNotReportedClasspathParameterizedInnerSupertypeDeclaresAFieldNamedArraysSliceViolation extends ClasspathGenericInnerMembers<Object>.ArraysInner {
	InputSpecificApiTypeShadowingArraysAsListNotReportedClasspathParameterizedInnerSupertypeDeclaresAFieldNamedArraysSliceViolation(ClasspathGenericInnerMembers<Object> outer) {
		outer.super();
	}

	int names() {
		return Arrays.asList("a", "b").size();
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_classpath_supertype_declares_the_member ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathJdkNamedMembers
// imports: java.util.Arrays
class InputSpecificApiTypeShadowingArraysAsListNotReportedClasspathSupertypeDeclaresTheMemberSliceViolation extends ClasspathJdkNamedMembers.ArraysHolder {
	int names() {
		return Arrays.asList("a", "b").size();
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_nested_arrays_class ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListNotReportedNestedArraysClassSliceViolation {
	static class Arrays {
		static List<String> asList(String... items) {
			return null;
		}
	}

	int names() {
		return Arrays.asList("a", "b").size();
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_static_on_demand_import_of_an_unreadable_class ===
// imports: static com.nonexistent.Holder.*
// imports: java.util.Arrays
class InputSpecificApiTypeShadowingArraysAsListNotReportedStaticOnDemandImportOfAnUnreadableClassSliceViolation {
	int names() {
		return Arrays.asList("a", "b").size();
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_static_on_demand_import_of_an_unreadable_class_beside_an_on_demand_jdk_import ===
// imports: static com.nonexistent.Holder.*
// imports: java.util.*
class InputSpecificApiTypeShadowingArraysAsListNotReportedStaticOnDemandImportOfAnUnreadableClassBesideAnOnDemandJdkImportSliceViolation {
	int names() {
		return Arrays.asList("a", "b").size();
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_not_reported_variable_named_arrays ===
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListNotReportedVariableNamedArraysSliceViolation {
	static class Helper {
		List<String> asList(String... items) {
			return null;
		}
	}

	int names(Helper Arrays) {
		return Arrays.asList("a", "b").size();
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_single_static_import_of_another_field_of_the_owner ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathTypeNamedFields.Assert
// imports: java.util.Arrays
class InputSpecificApiTypeShadowingArraysAsListSingleStaticImportOfAnotherFieldOfTheOwnerSliceViolation {
	Object holder() {
		return Assert;
	}

	int names() {
		return Arrays.asList("a", "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_static_on_demand_import_of_a_class_without_a_field_named_arrays ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathScopeConstants.*
// imports: java.util.Arrays
class InputSpecificApiTypeShadowingArraysAsListStaticOnDemandImportOfAClassWithoutAFieldNamedArraysSliceViolation {
	int names() {
		return Arrays.asList("a", "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: type_shadowing_arrays_as_list_static_on_demand_import_of_a_same_file_class_without_a_field_named_arrays ===
// package: com.etk2000.checkstyle.inputs.preferspecificapi
// imports: static com.etk2000.checkstyle.inputs.preferspecificapi.InputSpecificApiTypeShadowingArraysAsListStaticOnDemandImportOfASameFileClassWithoutAFieldNamedArraysSliceViolation.Holder.*
// imports: java.util.Arrays
// imports: java.util.List
class InputSpecificApiTypeShadowingArraysAsListStaticOnDemandImportOfASameFileClassWithoutAFieldNamedArraysSliceViolation {
	static class Holder {
		static final Lister Items = new Lister();
	}

	static class Lister {
		List<String> asList(String... items) {
			return null;
		}
	}

	int names() {
		return Arrays.asList("a", "b").size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of(...)' instead of 'Arrays.asList(...)'.
	}
}
// === end ===

// === case: type_shadowing_collect_to_list_beside_a_type_not_named_collectors ===
// imports: java.util.List
// imports: java.util.Objects
// imports: java.util.stream.Collector
// imports: java.util.stream.Collectors
class InputSpecificApiTypeShadowingCollectToListBesideATypeNotNamedCollectorsSliceViolation {
	static class Gatherers {
		static <T> Collector<T, ?, List<T>> toList() {
			return null;
		}
	}

	int copy(List<String> names) {
		return names.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size(); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}
}
// === end ===

// === case: type_shadowing_collect_to_list_collectors_declared_in_a_sibling_class ===
// imports: java.util.List
// imports: java.util.Objects
// imports: java.util.stream.Collectors
class InputSpecificApiTypeShadowingCollectToListCollectorsDeclaredInASiblingClassSliceViolation {
	static class Holder {
		int copy(List<String> names) {
			return names.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size(); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
		}
	}

	static class Other {
		static class Collectors {
		}
	}
}
// === end ===

// === case: type_shadowing_collect_to_list_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.List
// imports: java.util.Objects
// imports: java.util.stream.Collectors
class InputSpecificApiTypeShadowingCollectToListInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	int copy(List<String> names) {
		return names.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size(); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}
}
// === end ===

// === case: type_shadowing_collect_to_list_not_reported_nested_collectors_class ===
// imports: java.util.List
// imports: java.util.Objects
// imports: java.util.stream.Collector
// imports: java.util.stream.Collectors
class InputSpecificApiTypeShadowingCollectToListNotReportedNestedCollectorsClassSliceViolation {
	static class Collectors {
		static <T> Collector<T, ?, List<T>> toUnmodifiableList() {
			return null;
		}
	}

	int copy(List<String> names) {
		return names.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size();
	}
}
// === end ===

// === case: type_shadowing_collect_to_list_not_reported_variable_named_collectors ===
// imports: java.util.List
// imports: java.util.Objects
// imports: java.util.stream.Collector
// imports: java.util.stream.Collectors
class InputSpecificApiTypeShadowingCollectToListNotReportedVariableNamedCollectorsSliceViolation {
	static class Helper {
		<T> Collector<T, ?, List<T>> toUnmodifiableList() {
			return null;
		}
	}

	int copy(List<String> names, Helper Collectors) {
		return names.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size();
	}
}
// === end ===

// === case: type_shadowing_collect_to_list_single_static_import_of_a_method_named_collectors ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathTypeNamedFields.Collectors
// imports: java.util.List
// imports: java.util.Objects
// imports: java.util.stream.Collectors
class InputSpecificApiTypeShadowingCollectToListSingleStaticImportOfAMethodNamedCollectorsSliceViolation {
	int copy(List<String> names) {
		System.out.println(Collectors());
		return names.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableList()).size(); // violation [javaRelease>=16][minSdk>=34]: Use '.toList()' instead of '.collect(Collectors.toUnmodifiableList())'.
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_beside_a_type_not_named_collections ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsEmptyListBesideATypeNotNamedCollectionsSliceViolation {
	static class Lists {
		static <T> List<T> emptyList() {
			return null;
		}
	}

	int names() {
		return Collections.emptyList().size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of()' instead of 'Collections.emptyList()'.
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_collections_declared_in_a_sibling_class ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptyListCollectionsDeclaredInASiblingClassSliceViolation {
	static class Holder {
		int names() {
			return Collections.emptyList().size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of()' instead of 'Collections.emptyList()'.
		}
	}

	static class Other {
		static class Collections {
		}
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptyListInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	int names() {
		return Collections.emptyList().size(); // violation [javaRelease>=9][minSdk>=30]: Use 'List.of()' instead of 'Collections.emptyList()'.
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_not_reported_nested_collections_class ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsEmptyListNotReportedNestedCollectionsClassSliceViolation {
	static class Collections {
		static <T> List<T> emptyList() {
			return null;
		}
	}

	int names() {
		return Collections.emptyList().size();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_not_reported_nested_list_class ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptyListNotReportedNestedListClassSliceViolation {
	static class List {
	}

	int empty() {
		return Collections.emptyList().size();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_not_reported_parameter_named_list ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptyListNotReportedParameterNamedListSliceViolation {
	int empty(Object List) {
		return Collections.emptyList().size();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_not_reported_type_parameter_named_list ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptyListNotReportedTypeParameterNamedListSliceViolation {
	<List> int empty() {
		return Collections.emptyList().size();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_list_not_reported_variable_named_collections ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsEmptyListNotReportedVariableNamedCollectionsSliceViolation {
	static class Helper {
		List<String> emptyList() {
			return null;
		}
	}

	int names(Helper Collections) {
		return Collections.emptyList().size();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_map_not_reported_nested_map_class ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptyMapNotReportedNestedMapClassSliceViolation {
	static class Map {
	}

	int empty() {
		return Collections.emptyMap().size();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_map_not_reported_parameter_named_map ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptyMapNotReportedParameterNamedMapSliceViolation {
	int empty(Object Map) {
		return Collections.emptyMap().size();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_map_not_reported_type_parameter_named_map ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptyMapNotReportedTypeParameterNamedMapSliceViolation {
	<Map> int empty() {
		return Collections.emptyMap().size();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_set_not_reported_nested_set_class ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptySetNotReportedNestedSetClassSliceViolation {
	static class Set {
	}

	int empty() {
		return Collections.emptySet().size();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_set_not_reported_parameter_named_set ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptySetNotReportedParameterNamedSetSliceViolation {
	int empty(Object Set) {
		return Collections.emptySet().size();
	}
}
// === end ===

// === case: type_shadowing_collections_empty_set_not_reported_type_parameter_named_set ===
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsEmptySetNotReportedTypeParameterNamedSetSliceViolation {
	<Set> int empty() {
		return Collections.emptySet().size();
	}
}
// === end ===

// === case: type_shadowing_collections_sort_beside_a_type_not_named_collections ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsSortBesideATypeNotNamedCollectionsSliceViolation {
	static class Sorter {
		static void sort(List<String> list) {
		}
	}

	void order(List<String> names) {
		Collections.sort(names); // violation [javaRelease>=8][minSdk>=24]: Use '.sort(...)' instead of 'Collections.sort(...)'.
	}
}
// === end ===

// === case: type_shadowing_collections_sort_collections_declared_in_a_sibling_class ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsSortCollectionsDeclaredInASiblingClassSliceViolation {
	static class Holder {
		void order(List<String> names) {
			Collections.sort(names); // violation [javaRelease>=8][minSdk>=24]: Use '.sort(...)' instead of 'Collections.sort(...)'.
		}
	}

	static class Other {
		static class Collections {
		}
	}
}
// === end ===

// === case: type_shadowing_collections_sort_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsSortInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	void order(List<String> names) {
		Collections.sort(names); // violation [javaRelease>=8][minSdk>=24]: Use '.sort(...)' instead of 'Collections.sort(...)'.
	}
}
// === end ===

// === case: type_shadowing_collections_sort_not_reported_nested_collections_class ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsSortNotReportedNestedCollectionsClassSliceViolation {
	static class Collections {
		static void sort(List<String> list) {
		}
	}

	void order(List<String> names) {
		Collections.sort(names);
	}
}
// === end ===

// === case: type_shadowing_collections_unmodifiable_list_beside_a_type_not_named_collections ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsUnmodifiableListBesideATypeNotNamedCollectionsSliceViolation {
	static class Wrapper {
		static <T> List<T> unmodifiableList(List<T> list) {
			return list;
		}
	}

	int names() {
		return Collections.unmodifiableList(Arrays.asList("a", "b")).size(); // violation [javaRelease>=10][minSdk>=31]: Use 'List.of(...)' instead of 'Collections.unmodifiableList(...)'.
	}
}
// === end ===

// === case: type_shadowing_collections_unmodifiable_list_collections_declared_in_a_sibling_class ===
// imports: java.util.Arrays
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsUnmodifiableListCollectionsDeclaredInASiblingClassSliceViolation {
	static class Holder {
		int names() {
			return Collections.unmodifiableList(Arrays.asList("a", "b")).size(); // violation [javaRelease>=10][minSdk>=31]: Use 'List.of(...)' instead of 'Collections.unmodifiableList(...)'.
		}
	}

	static class Other {
		static class Collections {
		}
	}
}
// === end ===

// === case: type_shadowing_collections_unmodifiable_list_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.Arrays
// imports: java.util.Collections
class InputSpecificApiTypeShadowingCollectionsUnmodifiableListInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	int names() {
		return Collections.unmodifiableList(Arrays.asList("a", "b")).size(); // violation [javaRelease>=10][minSdk>=31]: Use 'List.of(...)' instead of 'Collections.unmodifiableList(...)'.
	}
}
// === end ===

// === case: type_shadowing_collections_unmodifiable_list_nested_arrays_class ===
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsUnmodifiableListNestedArraysClassSliceViolation {
	static class Arrays {
		static List<String> asList(String... items) {
			return null;
		}
	}

	int names() {
		return Collections.unmodifiableList(Arrays.asList("a", "b")).size();
	}
}
// === end ===

// === case: type_shadowing_collections_unmodifiable_list_not_reported_nested_collections_class ===
// imports: java.util.Arrays
// imports: java.util.Collections
// imports: java.util.List
class InputSpecificApiTypeShadowingCollectionsUnmodifiableListNotReportedNestedCollectionsClassSliceViolation {
	static class Collections {
		static <T> List<T> unmodifiableList(List<T> list) {
			return list;
		}
	}

	int names() {
		return Collections.unmodifiableList(Arrays.asList("a", "b")).size();
	}
}
// === end ===

// === case: type_shadowing_equals_empty_local_class_named_string_in_another_method ===
class InputPreferSpecificApiTypeShadowingEqualsEmptyLocalClassNamedStringInAnotherMethodSliceViolation {
	void declares() {
		class String {
		}

		System.out.println(new String());
	}

	boolean m(String s) {
		return s.equals(""); // violation: Use '.isEmpty()' instead of '.equals("")'.
	}
}
// === end ===

// === case: type_shadowing_equals_empty_not_reported_local_class_named_string ===
class InputPreferSpecificApiTypeShadowingEqualsEmptyNotReportedLocalClassNamedStringSliceViolation {
	boolean m() {
		class String {
		}

		final var s = new String();
		return s.equals("");
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_inherited_method_of_a_parameterized_inner_supertype ===
class InputSpecificApiTypeShadowingEqualsEmptyStringInheritedMethodOfAParameterizedInnerSupertypeSliceViolation {
	static class Outer<T> {
		class Inner {
			String name() {
				return "n";
			}
		}
	}

	static class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		boolean empty() {
			return name().equals(""); // violation: Use '.isEmpty()' instead of '.equals("")'.
		}
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_not_reported_record_accessor_typed_by_a_nested_string ===
class InputSpecificApiTypeShadowingEqualsEmptyStringNotReportedRecordAccessorTypedByANestedStringSliceViolation {
	record Entry(String text) {
		static class String {
		}
	}

	boolean empty(Entry entry) {
		return entry.text().equals("");
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_not_reported_record_component_of_a_record_implementing_an_unreadable_interface ===
// imports: com.nonexistent.Named
record InputSpecificApiTypeShadowingEqualsEmptyStringNotReportedRecordComponentOfARecordImplementingAnUnreadableInterfaceSliceViolation(String text) implements Named {
	boolean empty() {
		return text.equals("");
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_not_reported_record_component_typed_by_a_nested_string ===
record InputSpecificApiTypeShadowingEqualsEmptyStringNotReportedRecordComponentTypedByANestedStringSliceViolation(String text) {
	static class String {
	}

	boolean empty() {
		return text.equals("");
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_not_reported_type_variable_return_of_a_classpath_parameterized_inner_supertype ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathGenericOuter
class InputSpecificApiTypeShadowingEqualsEmptyStringNotReportedTypeVariableReturnOfAClasspathParameterizedInnerSupertypeSliceViolation extends ClasspathGenericOuter<String>.Inner {
	InputSpecificApiTypeShadowingEqualsEmptyStringNotReportedTypeVariableReturnOfAClasspathParameterizedInnerSupertypeSliceViolation(ClasspathGenericOuter<String> outer) {
		outer.super();
	}

	boolean empty() {
		return value().equals("");
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_not_reported_type_variable_return_of_a_parameterized_inner_supertype ===
class InputSpecificApiTypeShadowingEqualsEmptyStringNotReportedTypeVariableReturnOfAParameterizedInnerSupertypeSliceViolation {
	static class Outer<T> {
		class Inner {
			T value() {
				return null;
			}
		}
	}

	static class Sub extends Outer<String>.Inner {
		Sub(Outer<String> outer) {
			outer.super();
		}

		boolean empty() {
			return value().equals("");
		}
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_outer_field_read_in_a_parameterized_inner_supertype_subclass ===
class InputSpecificApiTypeShadowingEqualsEmptyStringOuterFieldReadInAParameterizedInnerSupertypeSubclassSliceViolation {
	static class Outer<T> {
		class Inner {
		}
	}

	class Sub extends Outer<Object>.Inner {
		Sub(Outer<Object> outer) {
			outer.super();
		}

		boolean empty() {
			return text.equals(""); // violation: Use '.isEmpty()' instead of '.equals("")'.
		}
	}

	final String text = "t";
}
// === end ===

// === case: type_shadowing_equals_empty_string_record_accessor_beside_a_type_not_named_string ===
class InputSpecificApiTypeShadowingEqualsEmptyStringRecordAccessorBesideATypeNotNamedStringSliceViolation {
	record Entry(String text) {
		static class Text {
		}
	}

	boolean empty(Entry entry) {
		return entry.text().equals(""); // violation: Use '.isEmpty()' instead of '.equals("")'.
	}
}
// === end ===

// === case: type_shadowing_equals_empty_string_record_component_beside_a_type_not_named_string ===
record InputSpecificApiTypeShadowingEqualsEmptyStringRecordComponentBesideATypeNotNamedStringSliceViolation(String text) {
	static class Text {
	}

	boolean empty() {
		return text.equals(""); // violation: Use '.isEmpty()' instead of '.equals("")'.
	}
}
// === end ===

// === case: type_shadowing_get_zero_beside_a_type_not_named_list ===
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroBesideATypeNotNamedListSliceViolation {
	static class Grid {
		int get(int index) {
			return index;
		}
	}

	String first(List<String> items) {
		return items.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: type_shadowing_get_zero_in_a_class_with_an_unreadable_supertype ===
// imports: com.nonexistent.Base
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroInAClassWithAnUnreadableSupertypeSliceViolation extends Base {
	String first(List<String> items) {
		return items.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
	}
}
// === end ===

// === case: type_shadowing_get_zero_list_declared_in_a_sibling_class ===
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroListDeclaredInASiblingClassSliceViolation {
	static class Holder {
		String first(List<String> items) {
			return items.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
		}
	}

	static class Other {
		static class List {
		}
	}
}
// === end ===

// === case: type_shadowing_get_zero_local_list_class_declared_after_the_call ===
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroLocalListClassDeclaredAfterTheCallSliceViolation {
	String first(List<String> items) {
		final var head = items.get(0); // violation [javaRelease>=21][minSdk>=35]: Use '.getFirst()' instead of '.get(0)'.
		class List {
		}

		return head;
	}
}
// === end ===

// === case: type_shadowing_get_zero_not_reported_local_list_class ===
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroNotReportedLocalListClassSliceViolation {
	int first() {
		class List {
			int get(int index) {
				return index;
			}
		}

		final var items = new List();
		return items.get(0);
	}
}
// === end ===

// === case: type_shadowing_get_zero_not_reported_nested_list_class ===
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroNotReportedNestedListClassSliceViolation {
	static class List {
		int get(int index) {
			return index;
		}
	}

	int first(List items) {
		return items.get(0);
	}
}
// === end ===

// === case: type_shadowing_get_zero_not_reported_type_parameter_named_list ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputSpecificApiTypeShadowingGetZeroNotReportedTypeParameterNamedListSliceViolation {
	<List extends ArrayList<String>> String first(List items) {
		return items.get(0);
	}
}
// === end ===

// === case: type_shadowing_index_of_char_beside_a_type_not_named_string ===
class InputSpecificApiTypeShadowingIndexOfCharBesideATypeNotNamedStringSliceViolation {
	static class Text {
		int indexOf(CharSequence text) {
			return 0;
		}
	}

	int find(String text) {
		return text.indexOf("x"); // violation: Use 'indexOf('x')' instead of 'indexOf("x")'.
	}
}
// === end ===

// === case: type_shadowing_index_of_char_not_reported_nested_string_class ===
class InputSpecificApiTypeShadowingIndexOfCharNotReportedNestedStringClassSliceViolation {
	static class String {
		int indexOf(CharSequence text) {
			return 0;
		}
	}

	int find(String text) {
		return text.indexOf("x");
	}
}
// === end ===

// === case: type_shadowing_index_of_contains_beside_a_type_not_named_string ===
// skip-reason: cannot rewrite: unrecognized API pattern
class InputSpecificApiTypeShadowingIndexOfContainsBesideATypeNotNamedStringSliceViolation {
	static class Text {
		int indexOf(CharSequence text) {
			return text.length();
		}
	}

	boolean has(String text) {
		return text.indexOf("xy") != -1; // violation: Use '.contains(...)' instead of '.indexOf(...) != -1'.
	}
}
// === end ===