package com.etk2000.checkstyle.inputs.prefercollectioninterface;

// === case: parameter_passed_to_a_static_imported_field_receiver_named_collections ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Collections
// imports: java.util.ArrayList
// imports: java.util.Collections
// imports: java.util.List
class InputCollectionInterfaceParameterPassedToAStaticImportedFieldReceiverNamedCollectionsSliceViolation {
	List<String> m(ArrayList<String> items) {
		return Collections.unmodifiableList(items);
	}
}
// === end ===

// === case: parameter_passed_to_collections_unmodifiable_list_warns ===
// imports: java.util.ArrayList
// imports: java.util.Collections
// imports: java.util.List
class InputCollectionInterfaceParameterPassedToCollectionsUnmodifiableListWarnsSliceViolation {
	List<String> m(ArrayList<String> items) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return Collections.unmodifiableList(items);
	}
}
// === end ===