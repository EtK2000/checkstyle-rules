package com.etk2000.checkstyle.inputs.preferimport;

// === case: bound_doubly_nested_own_type_same_fqn_strips ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportBoundDoublyNestedOwnTypeSameFqnStripsSliceViolation {
	static class Middle {
		static class Leaf {}

		com.etk2000.checkstyle.inputs.preferimport.InputPreferImportBoundDoublyNestedOwnTypeSameFqnStripsSliceViolation.Middle.Leaf leaf; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.inputs.preferimport.InputPreferImportBoundDoublyNestedOwnTypeSameFqnStripsSliceViolation.Middle.Leaf'.
	}
}
// === end ===

// === case: bound_foreign_on_demand_import_still_reported ===
// imports: java.awt.*
class InputPreferImportBoundForeignOnDemandImportStillReportedSliceViolation {
	java.util.List<String> names; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: bound_header_member_type_strips ===
abstract class InputPreferImportBoundHeaderMemberTypeStripsSliceViolation implements Comparable<java.util.Map.Entry<String, String>> { // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
	static class Entry {}
}
// === end ===

// === case: bound_import_suffix_name_still_reported ===
// imports: java.util.ArrayList
class InputPreferImportBoundImportSuffixNameStillReportedSliceViolation {
	java.util.List<String> names = new ArrayList<>(); // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: bound_java_lang_nested_name_still_reported ===
class InputPreferImportBoundJavaLangNestedNameStillReportedSliceViolation {
	com.foo.State state; // violation: Use an import instead of fully qualified name 'com.foo.State'.
}
// === end ===

// === case: bound_local_class_declared_later_still_reported ===
class InputPreferImportBoundLocalClassDeclaredLaterStillReportedSliceViolation {
	Object before() {
		final java.util.Locale before = null; // violation: Use an import instead of fully qualified name 'java.util.Locale'.
		class Locale {}

		return before;
	}
}
// === end ===

// === case: bound_local_class_named_in_its_member_header_is_read ===
class InputPreferImportBoundLocalClassNamedInItsMemberHeaderIsReadSliceViolation {
	void method() {
		class Local {
			class Inner extends Local {
				long max() {
					return java.lang.Long.MAX_VALUE; // violation: Use an import instead of fully qualified name 'java.lang.Long'.
				}
			}
		}
	}
}
// === end ===

// === case: bound_nested_own_type_same_fqn_strips ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportBoundNestedOwnTypeSameFqnStripsSliceViolation {
	static class Leaf {}

	com.etk2000.checkstyle.inputs.preferimport.InputPreferImportBoundNestedOwnTypeSameFqnStripsSliceViolation.Leaf leaf; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.inputs.preferimport.InputPreferImportBoundNestedOwnTypeSameFqnStripsSliceViolation.Leaf'.
}
// === end ===

// === case: bound_other_method_type_parameter_still_reported ===
class InputPreferImportBoundOtherMethodTypeParameterStillReportedSliceViolation {
	java.util.Stack<String> stack; // violation: Use an import instead of fully qualified name 'java.util.Stack'.

	<Stack> void other() {}
}
// === end ===

// === case: bound_out_of_scope_nested_type_still_reported ===
class InputPreferImportBoundOutOfScopeNestedTypeStillReportedSliceViolation {
	static class Holder {
		static class Vector {}
	}

	static class User {
		java.util.Vector<String> vector; // violation: Use an import instead of fully qualified name 'java.util.Vector'.
	}
}
// === end ===

// === case: bound_own_type_same_fqn_strips ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportBoundOwnTypeSameFqnStripsSliceViolation {
	com.etk2000.checkstyle.inputs.preferimport.InputPreferImportBoundOwnTypeSameFqnStripsSliceViolation self; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.inputs.preferimport.InputPreferImportBoundOwnTypeSameFqnStripsSliceViolation'.

	void receiver(com.etk2000.checkstyle.inputs.preferimport.InputPreferImportBoundOwnTypeSameFqnStripsSliceViolation this) {} // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.inputs.preferimport.InputPreferImportBoundOwnTypeSameFqnStripsSliceViolation'.
}
// === end ===

// === case: bound_record_component_member_type_beats_type_parameter_strips ===
// package: com.etk2000.checkstyle.inputs.preferimport
record InputPreferImportBoundRecordComponentMemberTypeBeatsTypeParameterStripsSliceViolation<Node>(com.etk2000.checkstyle.inputs.preferimport.InputPreferImportBoundRecordComponentMemberTypeBeatsTypeParameterStripsSliceViolation.Node node) { // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.inputs.preferimport.InputPreferImportBoundRecordComponentMemberTypeBeatsTypeParameterStripsSliceViolation.Node'.
	static class Node {}
}
// === end ===

// === case: bound_removed_java_lang_name_still_reported ===
class InputPreferImportBoundRemovedJavaLangNameStillReportedSliceViolation {
	com.foo.Compiler compiler; // violation: Use an import instead of fully qualified name 'com.foo.Compiler'.
}
// === end ===

// === case: bound_same_package_dependency_java_lang_name_beside_java_lang ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferImportBoundSamePackageDependencyJavaLangNameBesideJavaLangSliceViolation {
	java.lang.Process other;
	com.etk2000.checkstyle.testhelpers.Process process; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.Process'.
}
// === end ===

// === case: bound_same_package_dependency_java_lang_name_strips ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferImportBoundSamePackageDependencyJavaLangNameStripsSliceViolation {
	com.etk2000.checkstyle.testhelpers.Process process; // violation: Use an import instead of fully qualified name 'com.etk2000.checkstyle.testhelpers.Process'.
}
// === end ===

// === case: bound_sibling_top_level_member_type_bare_use_strips ===
class InputPreferImportBoundSiblingTopLevelMemberTypeBareUseStripsSliceHolder {
	static class Entry {}

	Entry own;
}

class InputPreferImportBoundSiblingTopLevelMemberTypeBareUseStripsSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: bound_sibling_top_level_member_type_strips ===
class InputPreferImportBoundSiblingTopLevelMemberTypeStripsSliceHolder {
	static class Entry {}
}

class InputPreferImportBoundSiblingTopLevelMemberTypeStripsSliceViolation {
	java.util.Map.Entry<String, String> entry; // violation: Use an import instead of fully qualified name 'java.util.Map.Entry'.
}
// === end ===

// === case: bound_single_type_import_beats_unknown_single_static ===
// imports: java.lang.Thread.State
// imports: static com.unknown.Missing.State
class InputPreferImportBoundSingleTypeImportBeatsUnknownSingleStaticSliceViolation {
	java.lang.Thread.State state; // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.
}
// === end ===

// === case: bound_single_type_import_beats_unknown_single_static_class_literal_strips ===
// imports: java.util.List
// imports: static com.unknown.Shapes.List
class InputPreferImportBoundSingleTypeImportBeatsUnknownSingleStaticClassLiteralStripsSliceViolation {
	Object type = java.util.List.class; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: bound_single_type_import_beats_unknown_single_static_expression_warns ===
// imports: java.util.List
// imports: static com.unknown.Shapes.List
class InputPreferImportBoundSingleTypeImportBeatsUnknownSingleStaticExpressionWarnsSliceViolation {
	List<String> names;
	Object made = java.util.List.of(); // violation (warning): Consider an import instead of fully qualified name 'java.util.List'; a class this file cannot read may give the short name another meaning.

	Object used() {
		return List;
	}
}
// === end ===

// === case: inherited_unknown_outer_nearer_same_type_strips ===
// imports: java.lang.Thread.State
class InputPreferImportInheritedUnknownOuterNearerSameTypeStripsSliceViolation extends MissingSupertype {
	static class Worker extends java.lang.Thread { // violation (warning): Consider an import instead of fully qualified name 'java.lang.Thread'; a class this file cannot read may give the short name another meaning.
		java.lang.Thread.State state; // violation: Use an import instead of fully qualified name 'java.lang.Thread.State'.
	}
}
// === end ===

// === case: inherited_unknown_outer_readable_inner_warns ===
class InputPreferImportInheritedUnknownOuterReadableInnerWarnsSliceViolation extends MissingSupertype {
	static class Inner extends java.util.ArrayList<String> { // violation (warning): Consider an import instead of fully qualified name 'java.util.ArrayList'; a class this file cannot read may give the short name another meaning.
		java.lang.Thread.State state; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Thread.State'; a class this file cannot read may give the short name another meaning.
	}
}
// === end ===

// === case: nested_bound_leaf_import_still_warns ===
// imports: java.security.KeyStore.Entry
// imports: java.util.Map
class InputPreferImportNestedBoundLeafImportStillWarnsSliceViolation {
	Entry entry;
	Map.Entry<String, String> e; // violation (warning): Consider importing the nested type 'Entry' instead of qualifying it through 'Map'.
}
// === end ===

// === case: static_import_single_field_same_name_type_position_strips ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportShadows.Double
class InputPreferImportStaticImportSingleFieldSameNameTypePositionStripsSliceViolation {
	java.lang.Double value; // violation: Use an import instead of fully qualified name 'java.lang.Double'.

	Object literal() {
		return java.lang.Double.class; // violation: Use an import instead of fully qualified name 'java.lang.Double'.
	}

	double max() {
		return java.lang.Double.MAX_VALUE;
	}

	Object used() {
		return Double;
	}
}
// === end ===

// === case: static_import_single_readable_owner_without_the_name_strips ===
// imports: java.nio.charset.Charset
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportBindings.Charset
class InputPreferImportStaticImportSingleReadableOwnerWithoutTheNameStripsSliceViolation {
	Object charset() {
		return java.nio.charset.Charset.defaultCharset(); // violation: Use an import instead of fully qualified name 'java.nio.charset.Charset'.
	}

	Object used() {
		return Charset();
	}
}
// === end ===

// === case: static_import_single_unknown_beside_local_type_position_warns ===
// imports: static com.unknown.Shapes.Double
class InputPreferImportStaticImportSingleUnknownBesideLocalTypePositionWarnsSliceViolation {
	java.lang.Double typed; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Double'; a class this file cannot read may give the short name another meaning.

	double max() {
		final Object Double = null;
		System.out.println(Double);
		return java.lang.Double.MAX_VALUE;
	}
}
// === end ===

// === case: static_import_single_unknown_expression_sites_warn ===
// imports: static com.unknown.Shapes.Double
class InputPreferImportStaticImportSingleUnknownExpressionSitesWarnSliceViolation {
	Object literal() {
		return java.lang.Double.class; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Double'; a class this file cannot read may give the short name another meaning.
	}

	double max() {
		return java.lang.Double.MAX_VALUE; // violation (warning): Consider an import instead of fully qualified name 'java.lang.Double'; a class this file cannot read may give the short name another meaning.
	}

	Object used() {
		return Double;
	}
}
// === end ===

// === case: static_import_single_unknown_other_package_name_warns ===
// imports: static com.unknown.Shapes.List
class InputPreferImportStaticImportSingleUnknownOtherPackageNameWarnsSliceViolation {
	java.util.List<String> names; // violation (warning): Consider an import instead of fully qualified name 'java.util.List'; a class this file cannot read may give the short name another meaning.

	Object used() {
		return List;
	}
}
// === end ===