package com.etk2000.checkstyle.inputs.preferimport;

// === case: canonical_lowercase_member_type_adds_import ===
class InputPreferImportCanonicalLowercaseMemberTypeAddsImportSliceViolation {
	com.etk2000.checkstyle.testhelpers.ClasspathLowercaseMemberType.inner value; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.ClasspathLowercaseMemberType.inner'.
}
// === end ===

// === case: canonical_new_adds_import ===
class InputPreferImportCanonicalNewAddsImportSliceViolation {
	Object pair = new java.util.AbstractMap.SimpleEntry<>("a", "b"); // violation: Use an import instead of fully qualified name 'java.util.AbstractMap.SimpleEntry'.
}
// === end ===

// === case: canonical_project_member_type_adds_import ===
class InputPreferImportCanonicalProjectMemberTypeAddsImportSliceViolation {
	com.etk2000.checkstyle.testhelpers.ClasspathSinkHolder.ListSink sink; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.ClasspathSinkHolder.ListSink'.
}
// === end ===

// === case: noncanonical_beside_canonical_spelling_imports_canonical ===
class InputPreferImportNoncanonicalBesideCanonicalSpellingImportsCanonicalSliceViolation {
	java.util.HashMap.Entry<String, String> entry; // violation (warning): Consider an import of the canonical name of 'java.util.HashMap.Entry' instead of writing it through a type that inherits it.
	java.util.Map.Entry<String, String> pair; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: noncanonical_beside_undecidable_bare_use_warns ===
// imports: com.other.*
class InputPreferImportNoncanonicalBesideUndecidableBareUseWarnsSliceViolation {
	Entry<String, String> bare;
	java.util.HashMap.Entry<String, String> entry; // violation (warning): Consider an import instead of fully qualified name 'java.util.HashMap.Entry'; a class this file cannot read may give the short name another meaning.
}
// === end ===

// === case: noncanonical_class_literal_reports_owner ===
class InputPreferImportNoncanonicalClassLiteralReportsOwnerSliceViolation {
	Object type = java.util.HashMap.Entry.class; // violation: Use an import instead of fully qualified name 'java.util.HashMap'.
}
// === end ===

// === case: noncanonical_constructor_reference_reports_owner ===
// imports: java.util.function.BiFunction
class InputPreferImportNoncanonicalConstructorReferenceReportsOwnerSliceViolation {
	BiFunction<String, String, Object> make = java.util.HashMap.SimpleEntry::new; // violation: Use an import instead of fully qualified name 'java.util.HashMap'.
}
// === end ===

// === case: noncanonical_extends_warns ===
class InputPreferImportNoncanonicalExtendsWarnsSliceViolation {
	static class Pair extends java.util.HashMap.SimpleEntry<String, String> { // violation (warning): Consider an import of the canonical name of 'java.util.HashMap.SimpleEntry' instead of writing it through a type that inherits it.
		Pair() {
			super("a", "b");
		}
	}
}
// === end ===

// === case: noncanonical_field_through_class_warns ===
class InputPreferImportNoncanonicalFieldThroughClassWarnsSliceViolation {
	java.util.HashMap.Entry<String, String> entry; // violation (warning): Consider an import of the canonical name of 'java.util.HashMap.Entry' instead of writing it through a type that inherits it.
}
// === end ===

// === case: noncanonical_field_through_interface_warns ===
class InputPreferImportNoncanonicalFieldThroughInterfaceWarnsSliceViolation {
	java.util.SortedMap.Entry<String, String> entry; // violation (warning): Consider an import of the canonical name of 'java.util.SortedMap.Entry' instead of writing it through a type that inherits it.
}
// === end ===

// === case: noncanonical_field_through_on_demand_owner_warns ===
// imports: java.util.HashMap.*
class InputPreferImportNoncanonicalFieldThroughOnDemandOwnerWarnsSliceViolation {
	java.util.HashMap.Entry<String, String> entry; // violation (warning): Consider an import of the canonical name of 'java.util.HashMap.Entry' instead of writing it through a type that inherits it.
}
// === end ===

// === case: noncanonical_field_through_project_class_warns ===
class InputPreferImportNoncanonicalFieldThroughProjectClassWarnsSliceViolation {
	com.etk2000.checkstyle.testhelpers.ClasspathSinkHolderChild.ListSink sink; // violation (warning): Consider an import of the canonical name of 'com.etk2000.checkstyle.testhelpers.ClasspathSinkHolderChild.ListSink' instead of writing it through a type that inherits it.
}
// === end ===

// === case: noncanonical_field_through_two_supertypes_warns ===
class InputPreferImportNoncanonicalFieldThroughTwoSupertypesWarnsSliceViolation {
	java.util.LinkedHashMap.SimpleEntry<String, String> pair; // violation (warning): Consider an import of the canonical name of 'java.util.LinkedHashMap.SimpleEntry' instead of writing it through a type that inherits it.
}
// === end ===

// === case: noncanonical_implements_warns ===
class InputPreferImportNoncanonicalImplementsWarnsSliceViolation {
	abstract static class Pair implements java.util.HashMap.Entry<String, String> {} // violation (warning): Consider an import of the canonical name of 'java.util.HashMap.Entry' instead of writing it through a type that inherits it.
}
// === end ===

// === case: noncanonical_method_reference_with_type_arguments_warns ===
// imports: java.util.function.ToIntFunction
class InputPreferImportNoncanonicalMethodReferenceWithTypeArgumentsWarnsSliceViolation {
	ToIntFunction<java.util.HashMap.Entry<String, String>> hash = // violation (warning): Consider an import of the canonical name of 'java.util.HashMap.Entry' instead of writing it through a type that inherits it.
			java.util.HashMap.Entry<String, String>::hashCode; // violation (warning): Consider an import of the canonical name of 'java.util.HashMap.Entry' instead of writing it through a type that inherits it.
}
// === end ===

// === case: noncanonical_new_warns ===
class InputPreferImportNoncanonicalNewWarnsSliceViolation {
	Object pair = new java.util.HashMap.SimpleEntry<>("a", "b"); // violation (warning): Consider an import of the canonical name of 'java.util.HashMap.SimpleEntry' instead of writing it through a type that inherits it.
}
// === end ===

// === case: noncanonical_static_call_reports_owner ===
class InputPreferImportNoncanonicalStaticCallReportsOwnerSliceViolation {
	Object order = java.util.HashMap.Entry.comparingByKey(); // violation: Use an import instead of fully qualified name 'java.util.HashMap'.
}
// === end ===

// === case: noncanonical_type_argument_warns ===
class InputPreferImportNoncanonicalTypeArgumentWarnsSliceViolation {
	Comparable<java.util.HashMap.Entry<String, String>> order; // violation (warning): Consider an import of the canonical name of 'java.util.HashMap.Entry' instead of writing it through a type that inherits it.
}
// === end ===

// === case: unloadable_member_type_adds_import ===
class InputPreferImportUnloadableMemberTypeAddsImportSliceViolation {
	com.unknown.Sub.Inner inner; // violation: Use an import instead of fully qualified name 'com.unknown.Sub.Inner'.
}
// === end ===