package com.etk2000.checkstyle.inputs.preferimport;

// === case: ignored_annotation_class_literal_outside_args_reported ===
// imports: com.etk2000.jia.Import
// imports: java.util.List
@Import(type = java.util.List.class, as = "L")
class InputPreferImportIgnoredAnnotationClassLiteralOutsideArgsReportedSliceViolation {
	Class<?> type() {
		return java.util.List.class; // violation: Use an import instead of fully qualified name 'java.util.List'.
	}
}
// === end ===

// === case: ignored_annotation_constant_expression_reported ===
// imports: com.etk2000.jia.Import
@Import(type = java.util.List.class, as = "L" + java.lang.Integer.MAX_VALUE) // violation: Use an import instead of fully qualified name 'java.lang.Integer'.
class InputPreferImportIgnoredAnnotationConstantExpressionReportedSliceViolation {}
// === end ===

// === case: ignored_annotation_default_value_reported ===
// package: com.etk2000.jia
// imports: java.util.List
@interface Import {
	String as();

	Class<?> type() default java.util.List.class; // violation: Use an import instead of fully qualified name 'java.util.List'.
}
// === end ===

// === case: ignored_annotation_fqn_name_reported_literal_silent ===
// imports: com.etk2000.jia.Import
@com.etk2000.jia.Import(type = java.util.List.class, as = "L") // violation: Use an import instead of fully qualified name 'com.etk2000.jia.Import'.
class InputPreferImportIgnoredAnnotationFqnNameReportedLiteralSilentSliceViolation {}
// === end ===

// === case: ignored_annotation_fqn_names_two_packages ===
@com.etk2000.jia.Import(type = java.util.List.class, as = "L")
class InputPreferImportIgnoredAnnotationFqnNamesTwoPackagesSliceViolation {}

@com.other.Import(type = java.util.Map.class, as = "M") // violation: Use an import instead of fully qualified name 'java.util.Map'.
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

	@Import(type = java.util.List.class, as = "L") // violation: Use an import instead of fully qualified name 'java.util.List'.
	static class Annotated {}
}
// === end ===

// === case: ignored_annotation_nested_fqn_names_reported ===
// imports: com.etk2000.jia.Import
// imports: com.etk2000.jia.Imports
@com.etk2000.jia.Imports(@com.etk2000.jia.Import(type = java.util.List.class, as = "L")) // violation: Use an import instead of fully qualified name 'com.etk2000.jia.Imports'. // violation: Use an import instead of fully qualified name 'com.etk2000.jia.Import'.
class InputPreferImportIgnoredAnnotationNestedFqnNamesReportedSliceViolation {}
// === end ===

// === case: ignored_annotation_unrelated_import_reported ===
// imports: com.other.Import
// imports: java.util.List
@Import(type = java.util.List.class, as = "L") // violation: Use an import instead of fully qualified name 'java.util.List'.
class InputPreferImportIgnoredAnnotationUnrelatedImportReportedSliceViolation {}
// === end ===

// === case: ignored_annotation_unresolved_name_reported ===
@Import(type = java.util.List.class, as = "L") // violation: Use an import instead of fully qualified name 'java.util.List'.
class InputPreferImportIgnoredAnnotationUnresolvedNameReportedSliceViolation {}
// === end ===