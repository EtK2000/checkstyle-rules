package com.etk2000.checkstyle.inputs.prefercollectioninterface;

// === case: parameter_passed_to_collections_unmodifiable_list_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceParameterPassedToCollectionsUnmodifiableListWarnsSliceViolation {
	List<String> m(ArrayList<String> items) {
		return List.copyOf(items);
	}
}
// === end ===