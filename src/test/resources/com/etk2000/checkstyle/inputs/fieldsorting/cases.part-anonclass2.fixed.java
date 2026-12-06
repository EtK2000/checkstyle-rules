package com.etk2000.checkstyle.inputs.fieldsorting;

// === case: anonclass_qualified_type ===
class InputFieldSortingAnonClassQualifiedTypeSliceViolation {
	final String label = "w";
	final Thread worker = new Thread() {
	};
}
// === end ===

// === case: anonclass_shadow_bare_this_member ===
class InputFieldSortingAnonClassShadowBareThisMemberSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String label = "inner", copy = label;
	};
}
// === end ===

// === case: anonclass_shadow_multi_var_member_last ===
class InputFieldSortingAnonClassShadowMultiVarMemberLastSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String alpha = "x", label = "inner", copy = label;
	};
}
// === end ===

// === case: anonclass_shadow_nested_own_read ===
class InputFieldSortingAnonClassShadowNestedOwnReadSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final Object inner = new Object() {
			final String label = "inner", copy = label;
		};
	};
}
// === end ===

// === case: anonclass_shadow_other_name_still_dependency ===
class InputFieldSortingAnonClassShadowOtherNameStillDependencySliceViolation {
	final String label = "w", name = "n";
	final Object holder = new Object() {
		final String label = "inner", copy = label + name;
	};
}
// === end ===

// === case: anonclass_shadow_outer_multi_var_secondary ===
class InputFieldSortingAnonClassShadowOuterMultiVarSecondarySliceViolation {
	final String alpha = "a", label = "w";
	final Object holder = new Object() {
		final String label = "inner", copy = label;
	};
}
// === end ===

// === case: anonclass_shadowed_member_name ===
class InputFieldSortingAnonClassShadowedMemberNameSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String label = "inner", copy = label;
	};
}
// === end ===

// === case: anonclass_two_anon_interleaved ===
class InputFieldSortingAnonClassTwoAnonInterleavedSliceViolation {
	final String alpha = "a", beta = "b";
	final Thread first = new Thread() {}, second = new Thread() {};
}
// === end ===

// === case: anonclass_unshadowed_member_name ===
class InputFieldSortingAnonClassUnshadowedMemberNameSliceViolation {
	final String label = "w";
	final Object holder = new Object() {
		final String own = "inner", copy = own;
	};
}
// === end ===