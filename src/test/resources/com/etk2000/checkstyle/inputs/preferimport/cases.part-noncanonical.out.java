package com.etk2000.checkstyle.inputs.preferimport;

// === case: canonical_lowercase_member_type_adds_import ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathLowercaseMemberType.inner
class InputPreferImportCanonicalLowercaseMemberTypeAddsImportSliceViolation {
	inner value;
}
// === end ===

// === case: canonical_new_adds_import ===
// imports: java.util.AbstractMap.SimpleEntry
class InputPreferImportCanonicalNewAddsImportSliceViolation {
	Object pair = new SimpleEntry<>("a", "b");
}
// === end ===

// === case: canonical_project_member_type_adds_import ===
// imports: com.etk2000.checkstyle.testhelpers.ClasspathSinkHolder.ListSink
class InputPreferImportCanonicalProjectMemberTypeAddsImportSliceViolation {
	ListSink sink;
}
// === end ===

// === case: noncanonical_beside_canonical_spelling_imports_canonical ===
// imports: java.util.Map.Entry
class InputPreferImportNoncanonicalBesideCanonicalSpellingImportsCanonicalSliceViolation {
	java.util.HashMap.Entry<String, String> entry;
	Entry<String, String> pair;
}
// === end ===

// === case: noncanonical_beside_undecidable_bare_use_warns ===
// imports: com.other.*
class InputPreferImportNoncanonicalBesideUndecidableBareUseWarnsSliceViolation {
	Entry<String, String> bare;
	java.util.HashMap.Entry<String, String> entry;
}
// === end ===

// === case: noncanonical_class_literal_reports_owner ===
// imports: java.util.HashMap
class InputPreferImportNoncanonicalClassLiteralReportsOwnerSliceViolation {
	Object type = HashMap.Entry.class;
}
// === end ===

// === case: noncanonical_constructor_reference_reports_owner ===
// imports: java.util.HashMap
// imports: java.util.function.BiFunction
class InputPreferImportNoncanonicalConstructorReferenceReportsOwnerSliceViolation {
	BiFunction<String, String, Object> make = HashMap.SimpleEntry::new;
}
// === end ===

// === case: noncanonical_extends_warns ===
class InputPreferImportNoncanonicalExtendsWarnsSliceViolation {
	static class Pair extends java.util.HashMap.SimpleEntry<String, String> {
		Pair() {
			super("a", "b");
		}
	}
}
// === end ===

// === case: noncanonical_field_through_class_warns ===
class InputPreferImportNoncanonicalFieldThroughClassWarnsSliceViolation {
	java.util.HashMap.Entry<String, String> entry;
}
// === end ===

// === case: noncanonical_field_through_interface_warns ===
class InputPreferImportNoncanonicalFieldThroughInterfaceWarnsSliceViolation {
	java.util.SortedMap.Entry<String, String> entry;
}
// === end ===

// === case: noncanonical_field_through_on_demand_owner_warns ===
// imports: java.util.HashMap.*
class InputPreferImportNoncanonicalFieldThroughOnDemandOwnerWarnsSliceViolation {
	java.util.HashMap.Entry<String, String> entry;
}
// === end ===

// === case: noncanonical_field_through_project_class_warns ===
class InputPreferImportNoncanonicalFieldThroughProjectClassWarnsSliceViolation {
	com.etk2000.checkstyle.testhelpers.ClasspathSinkHolderChild.ListSink sink;
}
// === end ===

// === case: noncanonical_field_through_two_supertypes_warns ===
class InputPreferImportNoncanonicalFieldThroughTwoSupertypesWarnsSliceViolation {
	java.util.LinkedHashMap.SimpleEntry<String, String> pair;
}
// === end ===

// === case: noncanonical_implements_warns ===
class InputPreferImportNoncanonicalImplementsWarnsSliceViolation {
	abstract static class Pair implements java.util.HashMap.Entry<String, String> {}
}
// === end ===

// === case: noncanonical_method_reference_with_type_arguments_warns ===
// imports: java.util.function.ToIntFunction
class InputPreferImportNoncanonicalMethodReferenceWithTypeArgumentsWarnsSliceViolation {
	ToIntFunction<java.util.HashMap.Entry<String, String>> hash =
			java.util.HashMap.Entry<String, String>::hashCode;
}
// === end ===

// === case: noncanonical_new_warns ===
class InputPreferImportNoncanonicalNewWarnsSliceViolation {
	Object pair = new java.util.HashMap.SimpleEntry<>("a", "b");
}
// === end ===

// === case: noncanonical_static_call_reports_owner ===
// imports: java.util.HashMap
class InputPreferImportNoncanonicalStaticCallReportsOwnerSliceViolation {
	Object order = HashMap.Entry.comparingByKey();
}
// === end ===

// === case: noncanonical_type_argument_warns ===
class InputPreferImportNoncanonicalTypeArgumentWarnsSliceViolation {
	Comparable<java.util.HashMap.Entry<String, String>> order;
}
// === end ===

// === case: unloadable_member_type_adds_import ===
// imports: com.unknown.Sub.Inner
class InputPreferImportUnloadableMemberTypeAddsImportSliceViolation {
	Inner inner;
}
// === end ===