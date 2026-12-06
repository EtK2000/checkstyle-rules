package com.etk2000.checkstyle.inputs.prefercollectioninterface;

// === case: record_accessor_is_refused_when_its_name_is_interrupted ===
// skip-reason: cannot replace the type: a record component and its accessor cannot be rewritten as one edit
class InputCollectionInterfaceInterruptedAccessorSliceViolation {
	private record Rows(java.util.ArrayList<String> items) { // violation: Use 'List' instead of 'ArrayList'.
		@Override
		public java./* q */util.ArrayList<String> items() { // violation: Use 'List' instead of 'ArrayList'.
			return items;
		}
	}
}
// === end ===

// === case: record_accessor_overload_with_parameters_is_flagged_warns ===
// imports: java.util.ArrayList
record InputCollectionInterfaceAccessorOverloadSliceViolation(ArrayList<String> items) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
	ArrayList<String> items(int limit) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return items;
	}
}
// === end ===

// === case: record_accessor_with_a_split_qualifier_rewrites_with_its_component ===
class InputCollectionInterfaceSplitQualifierAccessorSliceViolation {
	private record Rows(java.util.ArrayList<String> items) { // violation: Use 'List' instead of 'ArrayList'.
		@Override
		public java.util.
				ArrayList<String> items() { // violation: Use 'List' instead of 'ArrayList'.
			return items;
		}
	}
}
// === end ===

// === case: record_component_and_its_explicit_accessor_are_flagged_together_warns ===
// imports: java.util.ArrayList
record InputCollectionInterfaceExplicitAccessorSliceViolation(ArrayList<String> items) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
	@Override
	public ArrayList<String> items() { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return items;
	}
}
// === end ===

// === case: record_component_array_is_auto_fixable ===
// imports: java.util.ArrayList
class InputCollectionInterfaceArrayRecordSliceViolation {
	private record Rows(ArrayList<String>[] items) {} // violation: Use 'List' instead of 'ArrayList'.
}
// === end ===

// === case: record_component_flags_once_with_a_compact_constructor_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
record InputCollectionInterfaceCompactCtorSliceViolation(ArrayList<String> rows) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
	InputCollectionInterfaceCompactCtorSliceViolation {
		rows = new ArrayList<>(rows);
	}
}
// === end ===

// === case: record_component_flags_under_a_private_interface_method ===
// imports: java.util.ArrayList
interface InputCollectionInterfaceUnpinnedRows {
	private ArrayList<String> items() { // violation: Use 'List' instead of 'ArrayList'.
		return null;
	}
}

record InputCollectionInterfaceUnpinnedRecord(ArrayList<String> items) implements InputCollectionInterfaceUnpinnedRows {} // violation (warning): Consider using 'List' instead of 'ArrayList'.
// === end ===

// === case: record_component_flags_under_an_unrelated_interface_warns ===
// imports: java.io.Serializable
// imports: java.util.ArrayList
record InputCollectionInterfaceUnrelatedIfaceSliceViolation(ArrayList<String> rows) implements Serializable {} // violation (warning): Consider using 'List' instead of 'ArrayList'.
// === end ===

// === case: record_component_in_a_nested_record_warns ===
// imports: java.util.ArrayList
class InputCollectionInterfaceNestedRecordHolder {
	record Rows(ArrayList<String> items) {} // violation (warning): Consider using 'List' instead of 'ArrayList'.
}
// === end ===

// === case: record_component_in_a_private_record_is_auto_fixable ===
// imports: java.util.ArrayList
class InputCollectionInterfacePrivateRecordHolder {
	private record Rows(ArrayList<String> items) {} // violation: Use 'List' instead of 'ArrayList'.
}
// === end ===

// === case: record_component_in_an_unnameable_owner_is_auto_fixable ===
// imports: java.util.ArrayList
class InputCollectionInterfaceUnnameableRecordOwners {
	final Runnable held = new Runnable() {
		record InAnonymous(ArrayList<String> items) {} // violation: Use 'List' instead of 'ArrayList'.

		@Override
		public void run() {
		}
	};

	void m() {
		record InMethod(ArrayList<String> items) {} // violation: Use 'List' instead of 'ArrayList'.

		System.out.println(new InMethod(new ArrayList<>()));
	}
}
// === end ===

// === case: record_component_is_a_warning_when_a_body_method_returns_it ===
// imports: java.util.ArrayList
class InputCollectionInterfaceRecordCoupledBodySliceViolation {
	private record Rows(ArrayList<String> items) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		ArrayList<String> items(int limit) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
			return items;
		}
	}
}
// === end ===

// === case: record_component_is_a_warning_when_an_accessor_call_pins_it_warns ===
// imports: java.util.ArrayList
class InputCollectionInterfacePinnedAccessorSliceViolation {
	private record Rows(ArrayList<String> items) {} // violation (warning): Consider using 'List' instead of 'ArrayList'.

	private final Rows rows = new Rows(new ArrayList<>());

	private final ArrayList<String> pinned = rows.items();

	void use() {
		System.out.println(pinned);
	}
}
// === end ===

// === case: record_component_is_auto_fixable_when_the_accessor_call_takes_the_interface ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputCollectionInterfaceAcceptedAccessorSliceViolation {
	private record Rows(ArrayList<String> items) {} // violation: Use 'List' instead of 'ArrayList'.

	private final List<String> accepted = new Rows(new ArrayList<>()).items();

	void use() {
		System.out.println(accepted);
	}
}
// === end ===

// === case: record_component_is_refused_when_its_name_is_interrupted ===
// skip-reason: cannot replace the type: a record component and its accessor cannot be rewritten as one edit
class InputCollectionInterfaceInterruptedComponentSliceViolation {
	private record Rows(java./* q */util.ArrayList<String> items) {} // violation: Use 'List' instead of 'ArrayList'.
}
// === end ===

// === case: record_component_pinned_by_a_same_file_interface_accessor_warns ===
// imports: java.util.ArrayList
interface InputCollectionInterfacePinnedRows {
	ArrayList<String> items(); // violation (warning): Consider using 'List' instead of 'ArrayList'.
}

record InputCollectionInterfacePinnedRecord(ArrayList<String> items) implements InputCollectionInterfacePinnedRows {}
// === end ===

// === case: record_component_survives_a_differing_arity_constructor_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
record InputCollectionInterfaceRecordArityCtorSliceViolation(ArrayList<String> rows) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
	InputCollectionInterfaceRecordArityCtorSliceViolation(List<String> rows, int limit) {
		this(new ArrayList<>(rows.subList(0, limit)));
	}
}
// === end ===

// === case: record_component_uses_the_collection_interface_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
record InputCollectionInterfaceRecordComponentSliceViolation(ArrayList<String> items) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
	List<String> copy() {
		return new ArrayList<>(items);
	}
}
// === end ===

// === case: record_component_with_a_split_qualifier_rewrites_with_its_accessor ===
class InputCollectionInterfaceSplitQualifierComponentSliceViolation {
	private record Rows(
			java.
					util.ArrayList<String> items // violation: Use 'List' instead of 'ArrayList'.
	) {
		@Override
		public java.util.ArrayList<String> items() { // violation: Use 'List' instead of 'ArrayList'.
			return items;
		}
	}
}
// === end ===

// === case: record_component_with_a_supplementary_char_before_the_type ===
// imports: java.util.ArrayList
class InputCollectionInterfaceSupplementaryComponentSliceViolation {
	private interface Marker {}

	private record Rows(String a𝐀b, ArrayList<String> items) // violation: Use 'List' instead of 'ArrayList'.
			implements Marker {}
}
// === end ===

// === case: record_flags_only_the_collection_component_warns ===
// imports: java.util.ArrayList
// imports: java.util.List
record InputCollectionInterfaceRecordMultiComponentSliceViolation(String name, ArrayList<String> rows) { // violation (warning): Consider using 'List' instead of 'ArrayList'.
	List<String> copy() {
		return new ArrayList<>(rows);
	}
}
// === end ===

// === case: record_method_not_named_like_a_component_is_flagged_warns ===
// imports: java.util.ArrayList
record InputCollectionInterfaceUnrelatedRecordMethodSliceViolation(int count) {
	ArrayList<String> rows() { // violation (warning): Consider using 'List' instead of 'ArrayList'.
		return null;
	}
}
// === end ===