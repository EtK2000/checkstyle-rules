package com.etk2000.checkstyle.inputs.preferimport;

// === case: ignored_annotation_class_literal_outside_args_reported ===
// imports: com.etk2000.jia.Import
// imports: java.util.List
@Import(type = java.util.List.class, as = "L")
class InputPreferImportIgnoredAnnotationClassLiteralOutsideArgsReportedSliceViolation {
	Class<?> type() {
		return List.class;
	}
}
// === end ===

// === case: ignored_annotation_constant_expression_reported ===
// imports: com.etk2000.jia.Import
@Import(type = java.util.List.class, as = "L" + Integer.MAX_VALUE)
class InputPreferImportIgnoredAnnotationConstantExpressionReportedSliceViolation {}
// === end ===

// === case: ignored_annotation_default_value_reported ===
// package: com.etk2000.jia
// imports: java.util.List
@interface Import {
	String as();

	Class<?> type() default List.class;
}
// === end ===

// === case: ignored_annotation_fqn_name_reported_literal_silent ===
// imports: com.etk2000.jia.Import
@Import(type = java.util.List.class, as = "L")
class InputPreferImportIgnoredAnnotationFqnNameReportedLiteralSilentSliceViolation {}
// === end ===

// === case: ignored_annotation_fqn_names_two_packages ===
// imports: java.util.Map
@com.etk2000.jia.Import(type = java.util.List.class, as = "L")
class InputPreferImportIgnoredAnnotationFqnNamesTwoPackagesSliceViolation {}

@com.other.Import(type = Map.class, as = "M")
class InputPreferImportIgnoredAnnotationFqnNamesTwoPackagesOther {}
// === end ===

// === case: ignored_annotation_in_file_shadow_does_not_match ===
// imports: com.etk2000.jia.Import
// imports: java.util.List
class InputPreferImportIgnoredAnnotationInFileShadowDoesNotMatchSliceViolation {
	@interface Import {
		String as();

		Class<?> type();
	}

	@Import(type = List.class, as = "L")
	static class Annotated {}
}
// === end ===

// === case: ignored_annotation_nested_fqn_names_reported ===
// imports: com.etk2000.jia.Import
// imports: com.etk2000.jia.Imports
@Imports(@Import(type = java.util.List.class, as = "L"))
class InputPreferImportIgnoredAnnotationNestedFqnNamesReportedSliceViolation {}
// === end ===

// === case: ignored_annotation_unrelated_import_reported ===
// imports: com.other.Import
// imports: java.util.List
@Import(type = List.class, as = "L")
class InputPreferImportIgnoredAnnotationUnrelatedImportReportedSliceViolation {}
// === end ===

// === case: ignored_annotation_unresolved_name_reported ===
// imports: java.util.List
@Import(type = List.class, as = "L")
class InputPreferImportIgnoredAnnotationUnresolvedNameReportedSliceViolation {}
// === end ===