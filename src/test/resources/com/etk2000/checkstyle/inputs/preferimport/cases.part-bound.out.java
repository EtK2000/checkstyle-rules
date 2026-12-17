package com.etk2000.checkstyle.inputs.preferimport;

// === case: bound_doubly_nested_own_type_same_fqn_strips ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportBoundDoublyNestedOwnTypeSameFqnStripsSliceViolation {
	static class Middle {
		static class Leaf {}

		Leaf leaf;
	}
}
// === end ===

// === case: bound_foreign_on_demand_import_still_reported ===
// imports: java.awt.*
// imports: java.util.List
class InputPreferImportBoundForeignOnDemandImportStillReportedSliceViolation {
	List<String> names;
}
// === end ===

// === case: bound_header_member_type_strips ===
// imports: java.util.Map.Entry
abstract class InputPreferImportBoundHeaderMemberTypeStripsSliceViolation implements Comparable<Entry<String, String>> {
	static class Entry {}
}
// === end ===

// === case: bound_import_suffix_name_still_reported ===
// imports: java.util.ArrayList
// imports: java.util.List
class InputPreferImportBoundImportSuffixNameStillReportedSliceViolation {
	List<String> names = new ArrayList<>();
}
// === end ===

// === case: bound_java_lang_nested_name_still_reported ===
// imports: com.foo.State
class InputPreferImportBoundJavaLangNestedNameStillReportedSliceViolation {
	State state;
}
// === end ===

// === case: bound_local_class_declared_later_still_reported ===
// imports: java.util.Locale
class InputPreferImportBoundLocalClassDeclaredLaterStillReportedSliceViolation {
	Object before() {
		final Locale before = null;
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
					return Long.MAX_VALUE;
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

	Leaf leaf;
}
// === end ===

// === case: bound_other_method_type_parameter_still_reported ===
// imports: java.util.Stack
class InputPreferImportBoundOtherMethodTypeParameterStillReportedSliceViolation {
	Stack<String> stack;

	<Stack> void other() {}
}
// === end ===

// === case: bound_out_of_scope_nested_type_still_reported ===
// imports: java.util.Vector
class InputPreferImportBoundOutOfScopeNestedTypeStillReportedSliceViolation {
	static class Holder {
		static class Vector {}
	}

	static class User {
		Vector<String> vector;
	}
}
// === end ===

// === case: bound_own_type_same_fqn_strips ===
// package: com.etk2000.checkstyle.inputs.preferimport
class InputPreferImportBoundOwnTypeSameFqnStripsSliceViolation {
	InputPreferImportBoundOwnTypeSameFqnStripsSliceViolation self;

	void receiver(InputPreferImportBoundOwnTypeSameFqnStripsSliceViolation this) {}
}
// === end ===

// === case: bound_record_component_member_type_beats_type_parameter_strips ===
// package: com.etk2000.checkstyle.inputs.preferimport
record InputPreferImportBoundRecordComponentMemberTypeBeatsTypeParameterStripsSliceViolation<Node>(Node node) {
	static class Node {}
}
// === end ===

// === case: bound_removed_java_lang_name_still_reported ===
// imports: com.foo.Compiler
class InputPreferImportBoundRemovedJavaLangNameStillReportedSliceViolation {
	Compiler compiler;
}
// === end ===

// === case: bound_same_package_dependency_java_lang_name_beside_java_lang ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferImportBoundSamePackageDependencyJavaLangNameBesideJavaLangSliceViolation {
	java.lang.Process other;
	Process process;
}
// === end ===

// === case: bound_same_package_dependency_java_lang_name_strips ===
// package: com.etk2000.checkstyle.testhelpers
class InputPreferImportBoundSamePackageDependencyJavaLangNameStripsSliceViolation {
	Process process;
}
// === end ===

// === case: bound_sibling_top_level_member_type_bare_use_strips ===
// imports: java.util.Map.Entry
class InputPreferImportBoundSiblingTopLevelMemberTypeBareUseStripsSliceHolder {
	static class Entry {}

	Entry own;
}

class InputPreferImportBoundSiblingTopLevelMemberTypeBareUseStripsSliceViolation {
	Entry<String, String> entry;
}
// === end ===

// === case: bound_sibling_top_level_member_type_strips ===
// imports: java.util.Map.Entry
class InputPreferImportBoundSiblingTopLevelMemberTypeStripsSliceHolder {
	static class Entry {}
}

class InputPreferImportBoundSiblingTopLevelMemberTypeStripsSliceViolation {
	Entry<String, String> entry;
}
// === end ===

// === case: bound_single_type_import_beats_unknown_single_static ===
// imports: java.lang.Thread.State
// imports: static com.unknown.Missing.State
class InputPreferImportBoundSingleTypeImportBeatsUnknownSingleStaticSliceViolation {
	State state;
}
// === end ===

// === case: bound_single_type_import_beats_unknown_single_static_class_literal_strips ===
// imports: java.util.List
// imports: static com.unknown.Shapes.List
class InputPreferImportBoundSingleTypeImportBeatsUnknownSingleStaticClassLiteralStripsSliceViolation {
	Object type = List.class;
}
// === end ===

// === case: bound_single_type_import_beats_unknown_single_static_expression_warns ===
// imports: java.util.List
// imports: static com.unknown.Shapes.List
class InputPreferImportBoundSingleTypeImportBeatsUnknownSingleStaticExpressionWarnsSliceViolation {
	List<String> names;
	Object made = java.util.List.of();

	Object used() {
		return List;
	}
}
// === end ===

// === case: inherited_unknown_outer_nearer_same_type_strips ===
// imports: java.lang.Thread.State
class InputPreferImportInheritedUnknownOuterNearerSameTypeStripsSliceViolation extends MissingSupertype {
	static class Worker extends java.lang.Thread {
		State state;
	}
}
// === end ===

// === case: inherited_unknown_outer_readable_inner_warns ===
class InputPreferImportInheritedUnknownOuterReadableInnerWarnsSliceViolation extends MissingSupertype {
	static class Inner extends java.util.ArrayList<String> {
		java.lang.Thread.State state;
	}
}
// === end ===

// === case: nested_bound_leaf_import_still_warns ===
// imports: java.security.KeyStore.Entry
// imports: java.util.Map
class InputPreferImportNestedBoundLeafImportStillWarnsSliceViolation {
	Entry entry;
	Map.Entry<String, String> e;
}
// === end ===

// === case: static_import_single_field_same_name_type_position_strips ===
// imports: static com.etk2000.checkstyle.testhelpers.ClasspathStaticImportShadows.Double
class InputPreferImportStaticImportSingleFieldSameNameTypePositionStripsSliceViolation {
	Double value;

	Object literal() {
		return Double.class;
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
		return Charset.defaultCharset();
	}

	Object used() {
		return Charset();
	}
}
// === end ===

// === case: static_import_single_unknown_beside_local_type_position_warns ===
// imports: static com.unknown.Shapes.Double
class InputPreferImportStaticImportSingleUnknownBesideLocalTypePositionWarnsSliceViolation {
	java.lang.Double typed;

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
		return java.lang.Double.class;
	}

	double max() {
		return java.lang.Double.MAX_VALUE;
	}

	Object used() {
		return Double;
	}
}
// === end ===

// === case: static_import_single_unknown_other_package_name_warns ===
// imports: static com.unknown.Shapes.List
class InputPreferImportStaticImportSingleUnknownOtherPackageNameWarnsSliceViolation {
	java.util.List<String> names;

	Object used() {
		return List;
	}
}
// === end ===